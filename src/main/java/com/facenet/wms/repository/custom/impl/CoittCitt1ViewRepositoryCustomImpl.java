package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.CoittCitt1ViewEntity;
import com.facenet.wms.domain.QCoittCitt1ViewEntity;
import com.facenet.wms.repository.custom.CoittCitt1ViewRepositoryCustom;
import com.facenet.wms.service.dto.CoittDTO;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CoittCitt1ViewRepositoryCustomImpl implements CoittCitt1ViewRepositoryCustom {

    private final EntityManager entityManager;

    @Autowired
    public CoittCitt1ViewRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<CoittCitt1ViewEntity> getAll(PageFilterInput2<CoittDTO> input, Pageable pageable) {
        QCoittCitt1ViewEntity qCoittCitt1ViewEntity = QCoittCitt1ViewEntity.coittCitt1ViewEntity;
        CoittDTO coittDTO = input.getFilter();
        String common = input.getCommon();
        JPAQuery<CoittCitt1ViewEntity> query = new JPAQueryFactory(entityManager).selectFrom(qCoittCitt1ViewEntity);

        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qCoittCitt1ViewEntity.isActive.isTrue());

        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qCoittCitt1ViewEntity.productCode
                    .containsIgnoreCase(common)
                    .or(qCoittCitt1ViewEntity.proName.containsIgnoreCase(common))
                    .or(qCoittCitt1ViewEntity.unit.containsIgnoreCase(common))
                    .or(qCoittCitt1ViewEntity.version.containsIgnoreCase(common))
                    .or(qCoittCitt1ViewEntity.note.containsIgnoreCase(common))
                    .or(qCoittCitt1ViewEntity.notice.containsIgnoreCase(common))
            );
        }

        if (!StringUtils.isEmpty(coittDTO.getProductCode())) {
            booleanBuilder.and(qCoittCitt1ViewEntity.productCode.containsIgnoreCase(coittDTO.getProductCode()));
        }
        if (!StringUtils.isEmpty(coittDTO.getProName())) {
            booleanBuilder.and(qCoittCitt1ViewEntity.proName.containsIgnoreCase(coittDTO.getProName()));
        }
        if (!StringUtils.isEmpty(coittDTO.getUnit())) {
            booleanBuilder.and(qCoittCitt1ViewEntity.unit.containsIgnoreCase(coittDTO.getUnit()));
        }
        if (!StringUtils.isEmpty(coittDTO.getVersion())) {
            booleanBuilder.and(qCoittCitt1ViewEntity.version.containsIgnoreCase(coittDTO.getVersion()));
        }
        if (!StringUtils.isEmpty(coittDTO.getNote())) {
            booleanBuilder.and(qCoittCitt1ViewEntity.note.containsIgnoreCase(coittDTO.getNote()));
        }
        if (!StringUtils.isEmpty(coittDTO.getNotice())) {
            booleanBuilder.and(qCoittCitt1ViewEntity.notice.containsIgnoreCase(coittDTO.getNotice()));
        }
        if (coittDTO.getItemGroupCode() != null) {
            booleanBuilder.and(qCoittCitt1ViewEntity.itemGroupCode.eq(coittDTO.getItemGroupCode()));
        }
        if (coittDTO.getParent() != null) {
            booleanBuilder.and(qCoittCitt1ViewEntity.parent.eq(coittDTO.getParent()));
        }
        if (coittDTO.getStatus() != null) {
            booleanBuilder.and(qCoittCitt1ViewEntity.status.eq(coittDTO.getStatus()));
        }

//        if (!org.apache.commons.lang3.StringUtils.isEmpty(input.getSortProperty())) {
//            Path<Object> fieldPath = Expressions.path(Object.class, qCoittCitt1ViewEntity, input.getSortProperty());
//            query.orderBy(new OrderSpecifier(input.getSortOrder(), fieldPath));
//        }

        query.where(booleanBuilder);
        query.groupBy(qCoittCitt1ViewEntity.productCode);
        query.distinct();

        List<CoittCitt1ViewEntity> result = query.fetch();

        return new PageImpl<>(result, pageable, query.fetchCount());
    }

}
