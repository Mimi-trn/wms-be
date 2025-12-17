package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QConsignmentContractEntity;
import com.facenet.wms.domain.QCustomerEntity;
import com.facenet.wms.repository.custom.ConsignmentContractCustomRepositorty;
import com.facenet.wms.service.dto.ConsignmentContractDTO;
import com.facenet.wms.service.dto.QConsignmentContractDTO;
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
public class ConsignmentContractRepositortyImpl implements ConsignmentContractCustomRepositorty {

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
    public Page<ConsignmentContractDTO> getAll(PageFilterInput<ConsignmentContractDTO> input, Pageable pageable) {
        QConsignmentContractEntity qConsignmentContractEntity = QConsignmentContractEntity.consignmentContractEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<ConsignmentContractDTO> query = new JPAQueryFactory(em)
            .select(
                new QConsignmentContractDTO(
                    qConsignmentContractEntity.consignmentContractCode,
                    qConsignmentContractEntity.customerCode,
                    qCustomerEntity.customerName,
                    qCustomerEntity.customerPhone,
                    qCustomerEntity.customerEmail,
                    qCustomerEntity.address,
                    qConsignmentContractEntity.status,
                    qConsignmentContractEntity.note,
                    qConsignmentContractEntity.contractCreatedAt,
                    qConsignmentContractEntity.deliveryAt,
                    qConsignmentContractEntity.createdAt,
                    qConsignmentContractEntity.createdBy,
                    qConsignmentContractEntity.updatedAt,
                    qConsignmentContractEntity.updatedBy,
                    qConsignmentContractEntity.iqcCreated
                )
            )
            .from(qConsignmentContractEntity)
            .leftJoin(qCustomerEntity)
            .on(qConsignmentContractEntity.customerCode.equalsIgnoreCase(qCustomerEntity.customerCode));
        String common = input.getCommon();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qConsignmentContractEntity.consignmentContractCode
                    .containsIgnoreCase(common)
                    .or(qConsignmentContractEntity.customerCode.containsIgnoreCase(common))
                    .or(qCustomerEntity.customerName.containsIgnoreCase(common))
                    .or(qCustomerEntity.customerPhone.containsIgnoreCase(common))
                    //                    .or(qCustomerEntity.customerEmail.containsIgnoreCase(common))
                    .or(qCustomerEntity.address.containsIgnoreCase(common))
                    //                    .or(qConsignmentContractEntity.note.containsIgnoreCase(common))
                    .or(qConsignmentContractEntity.createdBy.containsIgnoreCase(common))
                //                    .or(qConsignmentContractEntity.updatedBy.containsIgnoreCase(common))
            );
        }

        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qConsignmentContractEntity.isActive.eq(true));
        booleanBuilder.and(qCustomerEntity.isActive.eq(true));
        if (!StringUtils.isEmpty(input.getFilter().getConsignmentContractCode())) {
            booleanBuilder.and(
                qConsignmentContractEntity.consignmentContractCode.containsIgnoreCase(input.getFilter().getConsignmentContractCode())
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qConsignmentContractEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCreatedBy())) {
            booleanBuilder.and(qConsignmentContractEntity.createdBy.containsIgnoreCase(input.getFilter().getCreatedBy()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUpdatedBy())) {
            booleanBuilder.and(qConsignmentContractEntity.updatedBy.containsIgnoreCase(input.getFilter().getUpdatedBy()));
        }
        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(qConsignmentContractEntity.status.eq(input.getFilter().getStatus()));
        }
        if (input.getFilter().getDeliveryAt() != null) {
            booleanBuilder.and(qConsignmentContractEntity.deliveryAt.goe(startOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getDeliveryAt2() != null) {
            booleanBuilder.and(qConsignmentContractEntity.deliveryAt.loe(endOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getContractCreatedAt() != null) {
            booleanBuilder.and(qConsignmentContractEntity.contractCreatedAt.goe(startOfDay(input.getFilter().getContractCreatedAt())));
        }
        if (input.getFilter().getContractCreatedAt2() != null) {
            booleanBuilder.and(qConsignmentContractEntity.contractCreatedAt.loe(endOfDay(input.getFilter().getContractCreatedAt2())));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qConsignmentContractEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qConsignmentContractEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(qConsignmentContractEntity.updatedAt.goe(startOfDay(input.getFilter().getUpdatedAt())));
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(qConsignmentContractEntity.updatedAt.loe(endOfDay(input.getFilter().getUpdatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerCode())) {
            booleanBuilder.and(qCustomerEntity.customerCode.containsIgnoreCase(input.getFilter().getCustomerCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerName())) {
            booleanBuilder.and(qCustomerEntity.customerName.containsIgnoreCase(input.getFilter().getCustomerName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerEmail())) {
            booleanBuilder.and(qCustomerEntity.customerEmail.containsIgnoreCase(input.getFilter().getCustomerEmail()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerPhone())) {
            booleanBuilder.and(qCustomerEntity.customerPhone.containsIgnoreCase(input.getFilter().getCustomerPhone()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getAddress())) {
            booleanBuilder.and(qCustomerEntity.address.containsIgnoreCase(input.getFilter().getAddress()));
        }
        if (input.getFilter().getIqcCreated() != null) {
            booleanBuilder.and(qConsignmentContractEntity.iqcCreated.eq(input.getFilter().getIqcCreated()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            if (input.getSortProperty().equalsIgnoreCase("customerCode")
                || input.getSortProperty().equalsIgnoreCase("customerName")
                || input.getSortProperty().equalsIgnoreCase("customerEmail")
                || input.getSortProperty().equalsIgnoreCase("customerPhone")
                || input.getSortProperty().equalsIgnoreCase("address")){
                Path<Object> fieldPath = Expressions.path(Object.class, qCustomerEntity, input.getSortProperty());
                if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                    query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
                } else {
                    query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
                }
            } else {
                Path<Object> fieldPath = Expressions.path(Object.class, qConsignmentContractEntity, input.getSortProperty());
                if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                    query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
                } else {
                    query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
                }
            }
        }

        query.where(booleanBuilder);
        List<ConsignmentContractDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
