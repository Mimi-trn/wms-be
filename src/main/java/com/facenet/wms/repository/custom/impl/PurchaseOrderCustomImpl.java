package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.PurchaseOrderEntity;
import com.facenet.wms.domain.QImportRequestEntity;
import com.facenet.wms.domain.QPurchaseOrderEntity;
import com.facenet.wms.repository.custom.PurchaseOrderCustomRepository;
import com.facenet.wms.security.AuthoritiesConstants;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.custom.SearchPODTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class PurchaseOrderCustomImpl implements PurchaseOrderCustomRepository {

    private final EntityManager entityManager;

    public PurchaseOrderCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<PurchaseOrderEntity> getAll(PageFilterInput<SearchPODTO> input, Pageable pageable) {
        SearchPODTO filter = input.getFilter();
        QPurchaseOrderEntity qPurchaseOrderEntity = QPurchaseOrderEntity.purchaseOrderEntity;
        JPAQuery<PurchaseOrderEntity> query = new JPAQueryFactory(entityManager).selectFrom(qPurchaseOrderEntity);
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        //booleanBuilder.and(qPurchaseOrderEntity.isActive.isTrue());
        if (!StringUtils.isEmpty(input.getCommon())) {
            String common = input.getCommon().trim();
            booleanBuilder.and(
                qPurchaseOrderEntity.poCode
                    .containsIgnoreCase(input.getCommon())
                    .or(qPurchaseOrderEntity.prCode.containsIgnoreCase(common))
                    .or(qPurchaseOrderEntity.updatedBy.containsIgnoreCase(common))
                    .or(qPurchaseOrderEntity.createdBy.containsIgnoreCase(common))
                    .or(qPurchaseOrderEntity.currency.stringValue().eq(common))
                    .or(qPurchaseOrderEntity.discount.stringValue().eq(common))
                    .or(qPurchaseOrderEntity.note.containsIgnoreCase(common))
            );
            if (StringUtils.containsAnyIgnoreCase(input.getCommon(), "trong nước")) {
                booleanBuilder.or(qPurchaseOrderEntity.source.eq(1));
            }
            if (StringUtils.containsAnyIgnoreCase(input.getCommon(), "quốc tế")) {
                booleanBuilder.or(qPurchaseOrderEntity.source.eq(2));
            }
        }
        if (!StringUtils.isEmpty(filter.getPoCode())) {
            booleanBuilder.and(qPurchaseOrderEntity.poCode.containsIgnoreCase(filter.getPoCode()));
        }
        if (!StringUtils.isEmpty(filter.getPrCode())) {
            booleanBuilder.and(qPurchaseOrderEntity.prCode.containsIgnoreCase(filter.getPrCode()));
        }
        if (!StringUtils.isEmpty(filter.getCreatedBy())) {
            booleanBuilder.and(qPurchaseOrderEntity.createdBy.containsIgnoreCase(filter.getCreatedBy()));
        }
        if (!StringUtils.isEmpty(filter.getNote())) {
            booleanBuilder.and(qPurchaseOrderEntity.note.containsIgnoreCase(filter.getNote()));
        }
        if (filter.getDiscount() != null) {
            booleanBuilder.and(qPurchaseOrderEntity.discount.eq(filter.getDiscount()));
        }
        if (filter.getStatus() != null) {
            booleanBuilder.and(qPurchaseOrderEntity.status.eq(filter.getStatus()));
        }
        if (filter.getSource() != null) {
            booleanBuilder.and(qPurchaseOrderEntity.source.eq(filter.getSource()));
        }
        if (ArrayUtils.isNotEmpty(filter.getDeliveryAt())) {
            booleanBuilder.and(qPurchaseOrderEntity.deliveryAt.between(filter.getDeliveryAt()[0], filter.getDeliveryAt()[1]));
        }
        if (ArrayUtils.isNotEmpty(filter.getDocumentAt())) {
            booleanBuilder.and(qPurchaseOrderEntity.documentAt.between(filter.getDocumentAt()[0], filter.getDocumentAt()[1]));
        }
        if (ArrayUtils.isNotEmpty(filter.getCreatedAt())) {
            LocalDate startDate = filter.getCreatedAt()[0];
            LocalDate endDate = filter.getCreatedAt()[1];

            booleanBuilder.and(
                qPurchaseOrderEntity.createdAt.between(
                    startDate.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                    endDate.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant()
                )
            );
        }

        if (ArrayUtils.isNotEmpty(filter.getUpdatedAt())) {
            LocalDate startDate = filter.getUpdatedAt()[0];
            LocalDate endDate = filter.getUpdatedAt()[1];

            booleanBuilder.and(
                qPurchaseOrderEntity.updatedAt.between(
                    startDate.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                    endDate.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant()
                )
            );
        }

        List<OrderSpecifier> orderBy = new LinkedList<>();
        orderBy.add(qPurchaseOrderEntity.status.asc());
        orderBy.add(qPurchaseOrderEntity.createdAt.desc());

        if (StringUtils.containsIgnoreCase(input.getSortProperty(), "createdAt")) {
            orderBy.remove(1);
        }

        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qPurchaseOrderEntity, input.getSortProperty());
            orderBy.add(new OrderSpecifier(Order.valueOf(input.getSortOrder()), fieldPath));
            query.orderBy(new OrderSpecifier(Order.valueOf(input.getSortOrder()), fieldPath));
        }

        query.where(booleanBuilder).orderBy(orderBy.toArray(OrderSpecifier[]::new));
        List<PurchaseOrderEntity> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    @Override
    public Page<PurchaseOrderEntity> getAvailablePo(PageFilterInput<SearchPODTO> input, Pageable pageable) {
        SearchPODTO filter = input.getFilter();
        QPurchaseOrderEntity qPurchaseOrderEntity = QPurchaseOrderEntity.purchaseOrderEntity;
        QImportRequestEntity qImportRequestEntity = QImportRequestEntity.importRequestEntity;
        JPAQuery<PurchaseOrderEntity> query = new JPAQueryFactory(entityManager).selectFrom(qPurchaseOrderEntity);
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qPurchaseOrderEntity.isActive.isTrue())
            .and(qPurchaseOrderEntity.status.eq(2));
        if (!StringUtils.isEmpty(filter.getPoCode())) {
            booleanBuilder.and(qPurchaseOrderEntity.poCode.containsIgnoreCase(filter.getPoCode()));
        }
        if (!StringUtils.isEmpty(filter.getPrCode())) {
            booleanBuilder.and(qPurchaseOrderEntity.prCode.containsIgnoreCase(filter.getPrCode()));
        }
        if (!StringUtils.isEmpty(filter.getCreatedBy())) {
            booleanBuilder.and(qPurchaseOrderEntity.createdBy.containsIgnoreCase(filter.getCreatedBy()));
        }
        if (!StringUtils.isEmpty(filter.getNote())) {
            booleanBuilder.and(qPurchaseOrderEntity.note.containsIgnoreCase(filter.getNote()));
        }
        if (filter.getDiscount() != null) {
            booleanBuilder.and(qPurchaseOrderEntity.discount.eq(filter.getDiscount()));
        }
        if (filter.getStatus() != null) {
            booleanBuilder.and(qPurchaseOrderEntity.status.eq(filter.getStatus()));
        }
        if (filter.getSource() != null) {
            booleanBuilder.and(qPurchaseOrderEntity.source.eq(filter.getSource()));
        }
        if (ArrayUtils.isNotEmpty(filter.getDeliveryAt())) {
            booleanBuilder.and(qPurchaseOrderEntity.deliveryAt.between(filter.getDeliveryAt()[0], filter.getDeliveryAt()[1]));
        }
        if (ArrayUtils.isNotEmpty(filter.getDocumentAt())) {
            booleanBuilder.and(qPurchaseOrderEntity.documentAt.between(filter.getDocumentAt()[0], filter.getDocumentAt()[1]));
        }
        if (ArrayUtils.isNotEmpty(filter.getCreatedAt())) {
            booleanBuilder.and(
                qPurchaseOrderEntity.createdAt.between(Instant.from(filter.getCreatedAt()[0]), Instant.from(filter.getCreatedAt()[1]))
            );
        }
        //        if (filter.getCreatedAt() != null) {
        //            Date date = Date.from(filter.getCreatedAt().atStartOfDay(ZoneId.systemDefault()).toInstant());
        //
        //            BooleanExpression compareDatePart = Expressions
        //                .dateTimeOperation(Date.class, Ops.DateTimeOps.DATE, qPurchaseOrderEntity.createdAt)
        //                .eq(date);
        //            booleanBuilder.and(compareDatePart);
        //        }
        List<OrderSpecifier> orderBy = new LinkedList<>();
        orderBy.add(qPurchaseOrderEntity.status.asc());
        orderBy.add(qPurchaseOrderEntity.createdAt.desc());

        if (StringUtils.containsIgnoreCase(input.getSortProperty(), "createdAt")) {
            orderBy.remove(1);
        }

        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qPurchaseOrderEntity, input.getSortProperty());
            orderBy.add(new OrderSpecifier(Order.valueOf(input.getSortOrder()), fieldPath));
            query.orderBy(new OrderSpecifier(Order.valueOf(input.getSortOrder()), fieldPath));
            //query.orderBy(orderBy.toArray(OrderSpecifier[]::new));
        }
        if (!SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.ADMIN) && !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.FCIM_ADMIN)) {
            if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.KEEPER)) {
                booleanBuilder.and(qPurchaseOrderEntity.status.ne(0));
            }
        }
        query.where(booleanBuilder).orderBy(orderBy.toArray(OrderSpecifier[]::new));
        List<PurchaseOrderEntity> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
