package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.Citt1Entity;
import com.facenet.wms.domain.QCitt1Entity;
import com.facenet.wms.repository.custom.Citt1CustomRepository;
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

public class Citt1RepositoryImpl implements Citt1CustomRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<Citt1Entity> getAll(PageFilterInput2<CoittDTO> input, Pageable pageable) {
        QCitt1Entity qCitt1Entity = QCitt1Entity.citt1Entity;
        CoittDTO citt1 = input.getFilter();
        String common = input.getCommon();

        JPAQuery<Citt1Entity> query = new JPAQueryFactory(em).selectFrom(qCitt1Entity);

        // Đặt phân trang
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qCitt1Entity.isActive.isTrue());

        // Lọc theo thông tin tìm kiếm chung
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qCitt1Entity.productCode
                    .containsIgnoreCase(common)
                    .or(qCitt1Entity.materialCode.containsIgnoreCase(common))
                    .or(qCitt1Entity.proName.containsIgnoreCase(common))
                    .or(qCitt1Entity.unit.containsIgnoreCase(common))
                    .or(qCitt1Entity.version.containsIgnoreCase(common))
                    .or(qCitt1Entity.note.containsIgnoreCase(common))
                    .or(qCitt1Entity.notice.containsIgnoreCase(common))
                    .or(qCitt1Entity.techName.containsIgnoreCase(common))
            );
        }

        // Lọc theo các điều kiện cụ thể
        if (!StringUtils.isEmpty(citt1.getProductCode())) {
            booleanBuilder.and(qCitt1Entity.materialCode.containsIgnoreCase(citt1.getProductCode()));
        }
        if (!StringUtils.isEmpty(citt1.getProName())) {
            booleanBuilder.and(qCitt1Entity.proName.containsIgnoreCase(citt1.getProName()));
        }
        if (!StringUtils.isEmpty(citt1.getTechName())) {
            booleanBuilder.and(qCitt1Entity.techName.containsIgnoreCase(citt1.getTechName()));
        }
        if (!StringUtils.isEmpty(citt1.getUnit())) {
            booleanBuilder.and(qCitt1Entity.unit.containsIgnoreCase(citt1.getUnit()));
        }
        if (!StringUtils.isEmpty(citt1.getVersion())) {
            booleanBuilder.and(qCitt1Entity.version.containsIgnoreCase(citt1.getVersion()));
        }
        if (!StringUtils.isEmpty(citt1.getNote())) {
            booleanBuilder.and(qCitt1Entity.note.containsIgnoreCase(citt1.getNote()));
        }
        if (!StringUtils.isEmpty(citt1.getNotice())) {
            booleanBuilder.and(qCitt1Entity.notice.containsIgnoreCase(citt1.getNotice()));
        }
        booleanBuilder.and(qCitt1Entity.itemGroupCode.eq(101));

        // Điều kiện lọc theo trạng thái
        if (citt1.getStatus() != null) {
            booleanBuilder.and(qCitt1Entity.status.eq(citt1.getStatus()));
        }

        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qCitt1Entity, input.getSortProperty());
            query.orderBy(new OrderSpecifier(input.getSortOrder(), fieldPath));
        }

        query.where(booleanBuilder);
        query.groupBy(qCitt1Entity.materialCode);
        query.distinct();
        query.limit(100);

        List<Citt1Entity> result = query.fetch();

        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
