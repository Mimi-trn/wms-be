package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QCustomerEntity;
import com.facenet.wms.domain.QProductOrderDetailEntity;
import com.facenet.wms.domain.QProductOrdersEntity;
import com.facenet.wms.repository.custom.ProductOrderCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.*;
import java.util.List;

@Repository
public class ProductOrderRepositoryImpl implements ProductOrderCustomRepository {
    @PersistenceContext
    private EntityManager em;

    Instant startOfDay(Instant instant){
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        LocalDate localDate = localDateTime.toLocalDate();
        LocalDateTime midnight = localDate.atStartOfDay();
        Instant instantAtMidnight = midnight.toInstant(ZoneOffset.UTC);
        return instantAtMidnight;
    }
    Instant endOfDay(Instant instant){
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        LocalDate localDate = localDateTime.toLocalDate();
        LocalDateTime endOfDay = localDate.atTime(LocalTime.MAX);
        Instant instantAtEndOfDay = endOfDay.toInstant(ZoneOffset.UTC);
        return instantAtEndOfDay;
    }

    @Override
    public Page<ProductOrderDTO> getAllPO(PageFilterInput<ProductOrderDTO> input, Pageable pageable) {
        QProductOrdersEntity qProductOrdersEntity = QProductOrdersEntity.productOrdersEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<ProductOrderDTO> query = new JPAQueryFactory(em)
            .select(
                new QProductOrderDTO(
                    qProductOrdersEntity.id,
                    qProductOrdersEntity.productOrderCode,
                    qCustomerEntity.customerCode,
                    qCustomerEntity.customerName,
                    qCustomerEntity.customerPhone,
                    qCustomerEntity.address,
                    qProductOrdersEntity.whStatus,
                    qProductOrdersEntity.note,
                    qProductOrdersEntity.deliveryAt,
                    qProductOrdersEntity.orderDate
                )
            )
            .from(qProductOrdersEntity)
            .leftJoin(qCustomerEntity).on(qProductOrdersEntity.customerCode.equalsIgnoreCase(qCustomerEntity.customerCode));
        String common = input.getCommon();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qProductOrdersEntity.productOrderCode.containsIgnoreCase(common)
                    .or(qProductOrdersEntity.customerCode.containsIgnoreCase(common))
                    .or(qCustomerEntity.customerName.containsIgnoreCase(common))
                    .or(qCustomerEntity.customerPhone.containsIgnoreCase(common))
                    .or(qCustomerEntity.address.containsIgnoreCase(common))
                    .or(qProductOrdersEntity.note.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qProductOrdersEntity.isActive.eq(true));
        booleanBuilder.and(qCustomerEntity.isActive.eq(true));
        if (!StringUtils.isEmpty(input.getFilter().getCustomerCode())) {
            booleanBuilder.and(qCustomerEntity.customerCode.containsIgnoreCase(input.getFilter().getCustomerCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerName())) {
            booleanBuilder.and(qCustomerEntity.customerName.containsIgnoreCase(input.getFilter().getCustomerName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerPhone())) {
            booleanBuilder.and(qCustomerEntity.customerPhone.containsIgnoreCase(input.getFilter().getCustomerPhone()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerAddress())) {
            booleanBuilder.and(qCustomerEntity.address.containsIgnoreCase(input.getFilter().getCustomerAddress()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductOrderCode())) {
            booleanBuilder.and(qProductOrdersEntity.productOrderCode.containsIgnoreCase(input.getFilter().getProductOrderCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())){
            booleanBuilder.and(qProductOrdersEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (input.getFilter().getDeliveryAt() != null) {
            booleanBuilder.and(qProductOrdersEntity.deliveryAt.goe(startOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getDeliveryAt2() != null) {
            booleanBuilder.and(qProductOrdersEntity.deliveryAt.loe(endOfDay(input.getFilter().getDeliveryAt2())));
        }
        if (input.getFilter().getOrderDate() != null) {
            booleanBuilder.and(qProductOrdersEntity.orderDate.goe(startOfDay(input.getFilter().getOrderDate())));
        }
        if (input.getFilter().getOrderDate2() != null) {
            booleanBuilder.and(qProductOrdersEntity.orderDate.loe(endOfDay(input.getFilter().getOrderDate2())));
        }
        if (input.getFilter().getWhStatus() != null) {
            booleanBuilder.and(qProductOrdersEntity.whStatus.eq(input.getFilter().getWhStatus()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            if (input.getSortProperty().equalsIgnoreCase("customerCode")
                || input.getSortProperty().equalsIgnoreCase("customerName")
                || input.getSortProperty().equalsIgnoreCase("customerEmail")
                || input.getSortProperty().equalsIgnoreCase("customerPhone")
                || input.getSortProperty().equalsIgnoreCase("customerAddress")){
                Path<Object> fieldPath = Expressions.path(Object.class, qCustomerEntity, input.getSortProperty());
                if (input.getSortProperty().equalsIgnoreCase("customerAddress")) {
                    fieldPath = Expressions.path(Object.class, qCustomerEntity, "address");
                }
                if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                    query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
                } else {
                    query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
                }
            } else {
                Path<Object> fieldPath = Expressions.path(Object.class, qProductOrdersEntity, input.getSortProperty());
                if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                    query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
                } else {
                    query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
                }
            }
        }

        query.where(booleanBuilder);
        List<ProductOrderDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    @Override
    public Page<ProductOrderDetailDTO> getPODetail(PageFilterInput<ProductOrderDetailDTO> input, Pageable pageable) {
        QProductOrderDetailEntity qProductOrderDetailEntity = QProductOrderDetailEntity.productOrderDetailEntity;
        JPAQuery<ProductOrderDetailDTO> query = new JPAQueryFactory(em)
            .select(
                new QProductOrderDetailDTO(
                    qProductOrderDetailEntity.id,
                    qProductOrderDetailEntity.note,
                    qProductOrderDetailEntity.productCode,
                    qProductOrderDetailEntity.productName,
                    qProductOrderDetailEntity.quantity,
                    qProductOrderDetailEntity.description,
                    qProductOrderDetailEntity.uom,
                    qProductOrderDetailEntity.holdQuantity,
                    qProductOrderDetailEntity.productOrderCode
                )
            )
            .from(qProductOrderDetailEntity);
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())){
            booleanBuilder.and(qProductOrderDetailEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductName())){
            booleanBuilder.and(qProductOrderDetailEntity.productName.containsIgnoreCase(input.getFilter().getProductName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getDescription())){
            booleanBuilder.and(qProductOrderDetailEntity.description.containsIgnoreCase(input.getFilter().getDescription()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())){
            booleanBuilder.and(qProductOrderDetailEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())){
            booleanBuilder.and(qProductOrderDetailEntity.uom.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductOrderCode())){
            booleanBuilder.and(qProductOrderDetailEntity.productOrderCode.containsIgnoreCase(input.getFilter().getProductOrderCode()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qProductOrderDetailEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }


        query.where(booleanBuilder);
        List<ProductOrderDetailDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
