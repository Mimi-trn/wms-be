package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QWarningEntity;
import com.facenet.wms.repository.custom.WarningCustomRepository;
import com.facenet.wms.service.dto.QWarningDTO;
import com.facenet.wms.service.dto.WarningDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.utils.Utils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

public class WarningCustomRepositoryImpl implements WarningCustomRepository {
    @PersistenceContext
    EntityManager entityManager;
    @Override
    public Page<WarningDTO> getAll(PageFilterInput<WarningDTO> input, Pageable pageable) {
        QWarningEntity qWarningEntity = QWarningEntity.warningEntity;
        JPAQuery<WarningDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QWarningDTO(
                    qWarningEntity.id,
                    qWarningEntity.warningCode,
                    qWarningEntity.content,
                    qWarningEntity.warningType,
                    qWarningEntity.status,
                    qWarningEntity.isRead,
                    qWarningEntity.createdAt
                )
            ).from(qWarningEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qWarningEntity.isActive.isTrue());
        if (!StringUtils.isEmpty(input.getCommon())) {
            booleanBuilder.and(
                qWarningEntity.warningCode
                    .containsIgnoreCase(input.getCommon())
                    .or(qWarningEntity.content.containsIgnoreCase(input.getCommon()))
            );
        }
        if(!StringUtils.isEmpty(input.getFilter().getWarningCode())){
            booleanBuilder.and(qWarningEntity.warningCode.containsIgnoreCase(input.getFilter().getWarningCode()));
        }
        if(!StringUtils.isEmpty(input.getFilter().getContent())){
            booleanBuilder.and(qWarningEntity.content.containsIgnoreCase(input.getFilter().getContent()));
        }
        if (input.getFilter().getId() != null){
            booleanBuilder.and(qWarningEntity.id.eq(input.getFilter().getId()));
        }
        if (input.getFilter().getWarningType() != null) {
            booleanBuilder.and(qWarningEntity.warningType.eq(input.getFilter().getWarningType()));
        }
        if (input.getFilter().getIsRead() != null) {
            booleanBuilder.and(qWarningEntity.isRead.eq(input.getFilter().getIsRead()));
        }
        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(qWarningEntity.status.eq(input.getFilter().getStatus()));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qWarningEntity.createdAt.goe(Utils.startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qWarningEntity.createdAt.loe(Utils.endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qWarningEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<WarningDTO> list = query.fetch();
        return new PageImpl<>(list, pageable, query.fetchCount());
    }
}
