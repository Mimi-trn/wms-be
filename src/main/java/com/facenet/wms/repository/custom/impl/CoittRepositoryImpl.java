package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.CoittEntity;
import com.facenet.wms.domain.QCoittEntity;
import com.facenet.wms.repository.custom.CoittCustomRepository;
import com.facenet.wms.service.dto.CoittDTO;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class CoittRepositoryImpl implements CoittCustomRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<CoittEntity> getAll(PageFilterInput2<CoittDTO> input, Pageable pageable) {
        QCoittEntity qCoittEntity = QCoittEntity.coittEntity;
        CoittDTO coittDTO = input.getFilter();
        String common = input.getCommon();
        JPAQuery<CoittEntity> query = new JPAQueryFactory(em).selectFrom(qCoittEntity);

        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qCoittEntity.isActive.isTrue());

        // Apply common filter
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qCoittEntity.productCode
                    .containsIgnoreCase(common)
                    .or(qCoittEntity.proName.containsIgnoreCase(common))
                    .or(qCoittEntity.unit.containsIgnoreCase(common))
                    .or(qCoittEntity.version.containsIgnoreCase(common))
                    .or(qCoittEntity.note.containsIgnoreCase(common))
                    .or(qCoittEntity.notice.containsIgnoreCase(common))
            );
        }

        // Apply other filters based on coittDTO
        if (!StringUtils.isEmpty(coittDTO.getProductCode())) {
            booleanBuilder.and(qCoittEntity.productCode.containsIgnoreCase(coittDTO.getProductCode()));
        }
        if (!StringUtils.isEmpty(coittDTO.getProName())) {
            booleanBuilder.and(qCoittEntity.proName.containsIgnoreCase(coittDTO.getProName()));
        }
        if (!StringUtils.isEmpty(coittDTO.getUnit())) {
            booleanBuilder.and(qCoittEntity.unit.containsIgnoreCase(coittDTO.getUnit()));
        }
        if (!StringUtils.isEmpty(coittDTO.getVersion())) {
            booleanBuilder.and(qCoittEntity.version.containsIgnoreCase(coittDTO.getVersion()));
        }
        if (!StringUtils.isEmpty(coittDTO.getNote())) {
            booleanBuilder.and(qCoittEntity.note.containsIgnoreCase(coittDTO.getNote()));
        }
        if (!StringUtils.isEmpty(coittDTO.getNotice())) {
            booleanBuilder.and(qCoittEntity.notice.containsIgnoreCase(coittDTO.getNotice()));
        }
        if (coittDTO.getItemGroupCode() != null) {
            booleanBuilder.and(qCoittEntity.itemGroupCode.eq(coittDTO.getItemGroupCode()));
        }
        if (coittDTO.getParent() != null) {
            booleanBuilder.and(qCoittEntity.parent.eq(coittDTO.getParent()));
        }
        if (coittDTO.getStatus() != null) {
            booleanBuilder.and(qCoittEntity.status.eq(coittDTO.getStatus()));
        }

        // Apply sorting if provided
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qCoittEntity, input.getSortProperty());
            query.orderBy(new OrderSpecifier(input.getSortOrder(), fieldPath));
        }

        query.where(booleanBuilder);
        query.groupBy(qCoittEntity.productCode);
        query.distinct();
        query.limit(100);

        // Fetch the result
        List<CoittEntity> result = query.fetch();

        // Return the result as a Page
        return new PageImpl<>(result, pageable, query.fetchCount());
    }


}
