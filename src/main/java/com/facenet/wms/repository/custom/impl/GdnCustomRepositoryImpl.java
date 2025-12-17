package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.GdnRepository;
import com.facenet.wms.repository.custom.GdnCustomRepository;
import com.facenet.wms.service.dto.GdnDTO;
import com.facenet.wms.service.dto.QGdnDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.*;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class GdnCustomRepositoryImpl implements GdnCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private GdnRepository gdnRepository;

    Instant startOfDay(Instant instant) {
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        LocalDate localDate = localDateTime.toLocalDate();
        LocalDateTime midnight = localDate.atStartOfDay();
        Instant instantAtMidnight = midnight.toInstant(ZoneOffset.UTC);
        return instantAtMidnight;
    }

    Instant endOfDay(Instant instant) {
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        LocalDate localDate = localDateTime.toLocalDate();
        LocalDateTime endOfDay = localDate.atTime(LocalTime.MAX);
        Instant instantAtEndOfDay = endOfDay.toInstant(ZoneOffset.UTC);
        return instantAtEndOfDay;
    }

    @Override
    public Page<GdnDTO> getAll(PageFilterInput<GdnDTO> input, Pageable pageable) {
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        QExportRequestEntity qExportRequestEntity = QExportRequestEntity.exportRequestEntity;
        JPAQuery<GdnDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGdnDTO(
                    qGdnEntity.id,
                    qGdnEntity.gdnCode,
                    qGdnEntity.exportRequestCode,
                    qGdnEntity.exportType,
                    qGdnEntity.warehouseCode,
                    qGdnEntity.woCode,
                    qGdnEntity.startAt,
                    qGdnEntity.endAt,
                    qGdnEntity.approverName,
                    qGdnEntity.approverCode,
                    qGdnEntity.status,
                    qGdnEntity.note,
                    qGdnEntity.createdAt,
                    qGdnEntity.createdBy,
                    qGdnEntity.updatedAt,
                    qGdnEntity.lotId,
                    qGdnEntity.lotNumber,
                    qGdnEntity.receiverCode,
                    qGdnEntity.receiverName,
                    qGdnEntity.shipperCode,
                    qGdnEntity.shipperName,
                    qGdnEntity.deliveryAt,
                    qGdnEntity.exportStatus,
                    qGdnEntity.exportAt,
                    qGdnEntity.soCode,
                    qGdnEntity.productCode,
                    qGdnEntity.productName,
                    qGdnEntity.exportTypeId,
                    qGdnEntity.productType,
                    qGdnEntity.customerName,
                    qGdnEntity.bplName,
                    qGdnEntity.docDate,
                    qGdnEntity.postDate
                )
            )
            .from(qGdnEntity);
        String common = input.getCommon().trim();
        BooleanBuilder booleanBuilder = new BooleanBuilder();

        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qGdnEntity.gdnCode
                    .containsIgnoreCase(common)
                    .or(qGdnEntity.exportRequestCode.containsIgnoreCase(common))
                    .or(qGdnEntity.warehouseCode.containsIgnoreCase(common))
                    .or(qGdnEntity.woCode.containsIgnoreCase(common))
                    .or(qGdnEntity.soCode.containsIgnoreCase(common))
                    .or(qGdnEntity.approverCode.containsIgnoreCase(common))
                    .or(qGdnEntity.createdBy.containsIgnoreCase(common))
                    .or(qGdnEntity.productCode.containsIgnoreCase(common))
                    .or(qGdnEntity.productName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qGdnEntity.isActive.eq(true));

        if (!StringUtils.isEmpty(input.getFilter().getGdnCode())) {
            booleanBuilder.and(qGdnEntity.gdnCode.containsIgnoreCase(input.getFilter().getGdnCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getExportRequestCode())) {
            booleanBuilder.and(qGdnEntity.exportRequestCode.containsIgnoreCase(input.getFilter().getExportRequestCode().trim()));
        }
        if (input.getFilter().getExportType() != null) {
            booleanBuilder.and(qGdnEntity.exportType.eq(input.getFilter().getExportType()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qGdnEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWoCode())) {
            booleanBuilder.and(qGdnEntity.woCode.containsIgnoreCase(input.getFilter().getWoCode().trim()));
        }
        if (input.getFilter().getStartAt() != null) {
            booleanBuilder.and(qGdnEntity.startAt.goe(startOfDay(input.getFilter().getStartAt())));
        }
        if (input.getFilter().getStartAt2() != null) {
            booleanBuilder.and(qGdnEntity.startAt.loe(endOfDay(input.getFilter().getStartAt2())));
        }
        if (input.getFilter().getEndAt() != null) {
            booleanBuilder.and(qGdnEntity.endAt.goe(startOfDay(input.getFilter().getEndAt())));
        }
        if (input.getFilter().getEndAt2() != null) {
            booleanBuilder.and(qGdnEntity.endAt.loe(endOfDay(input.getFilter().getEndAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getReceiverName())) {
            booleanBuilder.and(qGdnEntity.receiverName.containsIgnoreCase(input.getFilter().getReceiverName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getApproverName())) {
            booleanBuilder.and(qGdnEntity.approverName.containsIgnoreCase(input.getFilter().getApproverName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getApproverCode())) {
            booleanBuilder.and(qGdnEntity.approverCode.containsIgnoreCase(input.getFilter().getApproverCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getInventoryFormCode())) {
            booleanBuilder.and(qGdnEntity.inventoryFormCode.containsIgnoreCase(input.getFilter().getInventoryFormCode().trim()));
        }
        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(qGdnEntity.status.eq(input.getFilter().getStatus()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qGdnEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qGdnEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qGdnEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCreatedBy())) {
            booleanBuilder.and(qGdnEntity.createdBy.containsIgnoreCase(input.getFilter().getCreatedBy()));
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(qGdnEntity.updatedAt.goe(startOfDay(input.getFilter().getUpdatedAt())));
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(qGdnEntity.updatedAt.loe(endOfDay(input.getFilter().getUpdatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getLotId())) {
            booleanBuilder.and(qGdnEntity.lotId.containsIgnoreCase(input.getFilter().getLotId().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getReceiverCode())) {
            booleanBuilder.and(qGdnEntity.receiverCode.containsIgnoreCase(input.getFilter().getReceiverCode().trim()));
        }
        if (input.getFilter().getDeliveryAt() != null) {
            booleanBuilder.and(qGdnEntity.deliveryAt.goe(startOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getDeliveryAt2() != null) {
            booleanBuilder.and(qGdnEntity.deliveryAt.loe(endOfDay(input.getFilter().getDeliveryAt2())));
        }
        if (input.getFilter().getExportStatus() != null) {
            booleanBuilder.and(qGdnEntity.exportStatus.eq(input.getFilter().getExportStatus()));
        }
        if (input.getFilter().getExportAt() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.goe(startOfDay(input.getFilter().getExportAt())));
        }
        if (input.getFilter().getExportAt2() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.loe(endOfDay(input.getFilter().getExportAt2())));
        }
        if (input.getFilter().getProductType() != null) {
            booleanBuilder.and(qGdnEntity.productType.eq(input.getFilter().getProductType()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWoCode())) {
            booleanBuilder.and(qGdnEntity.woCode.containsIgnoreCase(input.getFilter().getWoCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qGdnEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductName())) {
            booleanBuilder.and(qGdnEntity.productName.containsIgnoreCase(input.getFilter().getProductName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getExportTypeId())) {
            booleanBuilder.and(qGdnEntity.exportTypeId.containsIgnoreCase(input.getFilter().getExportTypeId().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getBplName())) {
            booleanBuilder.and(qGdnEntity.bplName.containsIgnoreCase(input.getFilter().getBplName()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qGdnEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }

        query.where(booleanBuilder).orderBy(qGdnEntity.docDate.desc(), qGdnEntity.gdnCode.asc());
        List<GdnDTO> list = query.fetch();

        return new PageImpl<>(list, pageable, query.fetchCount());
    }

    @Override
    public GdnDTO getGdnDetail(String gdnCode) {
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        QExportRequestEntity qExportRequestEntity = QExportRequestEntity.exportRequestEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<GdnDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGdnDTO(
                    qGdnEntity.id,
                    qGdnEntity.gdnCode,
                    qGdnEntity.exportRequestCode,
                    qGdnEntity.exportType,
                    qGdnEntity.warehouseCode,
                    qGdnEntity.woCode,
                    qExportRequestEntity.startAt,
                    qExportRequestEntity.endAt,
                    qCustomerEntity.customerCode,
                    qGdnEntity.customerName,
                    qCustomerEntity.address,
                    qCustomerEntity.customerPhone,
                    qGdnEntity.approverName,
                    qGdnEntity.approverCode,
                    qGdnEntity.status,
                    qGdnEntity.note,
                    qGdnEntity.createdAt,
                    qGdnEntity.createdBy,
                    qGdnEntity.updatedAt,
                    qGdnEntity.lotId,
                    qGdnEntity.lotNumber,
                    qExportRequestEntity.receiverCode,
                    qExportRequestEntity.receiverName,
                    qGdnEntity.shipperCode,
                    qGdnEntity.shipperName,
                    qGdnEntity.deliveryAt,
                    qGdnEntity.exportStatus,
                    qGdnEntity.exportAt,
                    qGdnEntity.soCode,
                    qGdnEntity.productCode,
                    qGdnEntity.productName,
                    qGdnEntity.exportTypeId,
                    qGdnEntity.productType,
                    qGdnEntity.bplName,
                    qGdnEntity.docDate,
                    qGdnEntity.postDate
                )
            )
            .from(qGdnEntity)
            .leftJoin(qExportRequestEntity)
            .on(qGdnEntity.exportRequestCode.equalsIgnoreCase(qExportRequestEntity.exportRequestCode))
            .leftJoin(qCustomerEntity)
            .on(qExportRequestEntity.customerCode.equalsIgnoreCase(qCustomerEntity.customerCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qGdnEntity.isActive.eq(true));
        booleanBuilder.and(qExportRequestEntity.isActive.eq(true).or(qExportRequestEntity.isActive.isNull()));
        booleanBuilder.and(qCustomerEntity.isActive.eq(true).or(qCustomerEntity.isActive.isNull()));
        booleanBuilder.and(qGdnEntity.gdnCode.eq(gdnCode));
        query.where(booleanBuilder);
        GdnDTO gdnDTO = query.fetch().get(0);
        return gdnDTO;
    }

}
