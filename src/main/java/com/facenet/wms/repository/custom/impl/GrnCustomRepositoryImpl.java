package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.GrnRepository;
import com.facenet.wms.repository.custom.GrnCustomRepository;
import com.facenet.wms.security.AuthoritiesConstants;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.utils.Constants;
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
import java.time.*;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class GrnCustomRepositoryImpl implements GrnCustomRepository {

    @Autowired
    private GrnRepository grnRepository;

    @PersistenceContext
    private EntityManager entityManager;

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
    public Page<GrnDTO> getAll(PageFilterInput<GrnDTO> input, Pageable pageable) {
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QPurchaseOrderEntity qPurchaseOrderEntity = QPurchaseOrderEntity.purchaseOrderEntity;
        QConsignmentContractEntity qConsignmentContractEntity = QConsignmentContractEntity.consignmentContractEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<GrnDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGrnDTO(
                    qGrnEntity.id,
                    qGrnEntity.grnCode,
                    qGrnEntity.importRequestCode,
                    qGrnEntity.importType,
                    qGrnEntity.warehouseCode,
                    qGrnEntity.poCode,
                    qGrnEntity.deliveryAt,
                    qGrnEntity.shipper,
                    qGrnEntity.consignmentContractCode,
                    qGrnEntity.customerCode,
                    qGrnEntity.customerName,
                    qGrnEntity.customerAddress,
                    qGrnEntity.customerPhone,
                    qConsignmentContractEntity.contractCreatedAt,
                    qGrnEntity.returnReceiptCode,
                    qGrnEntity.soCode,
                    qGrnEntity.woCode,
                    qGrnEntity.createdAt,
                    qGrnEntity.createdBy,
                    qGrnEntity.updatedAt,
                    qGrnEntity.note,
                    qGrnEntity.status,
                    qGrnEntity.approverCode,
                    qGrnEntity.approverName,
                    qGrnEntity.importAt,
                    qGrnEntity.importStatus,
                    qGrnEntity.productCode,
                    qGrnEntity.productName,
                    qGrnEntity.importTypeId,
                    qGrnEntity.vendorCode,
                    qGrnEntity.vendorName,
                    qGrnEntity.bplName,
                    qGrnEntity.docDate,
                    qGrnEntity.postDate
                )
            )
            .from(qGrnEntity)
            //            .leftJoin(qPurchaseOrderEntity)
            //            .on(qGrnEntity.poCode.equalsIgnoreCase(qPurchaseOrderEntity.poCode))
            .leftJoin(qConsignmentContractEntity)
            .on(qGrnEntity.consignmentContractCode.equalsIgnoreCase(qConsignmentContractEntity.consignmentContractCode));
        String common = input.getCommon().trim();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qGrnEntity.importRequestCode
                    .containsIgnoreCase(common)
                    .or(qGrnEntity.warehouseCode.containsIgnoreCase(common))
                    .or(qGrnEntity.poCode.containsIgnoreCase(common))
                    .or(qGrnEntity.consignmentContractCode.containsIgnoreCase(common))
                    .or(qGrnEntity.soCode.containsIgnoreCase(common))
                    .or(qGrnEntity.customerCode.containsIgnoreCase(common))
                    .or(qGrnEntity.grnCode.containsIgnoreCase(common))
                    .or(qGrnEntity.note.containsIgnoreCase(common))
                    .or(qGrnEntity.importTypeId.containsIgnoreCase(common))
                    .or(qGrnEntity.updatedBy.containsIgnoreCase(common))
                    .or(qGrnEntity.productCode.containsIgnoreCase(common))
                    .or(qGrnEntity.productName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qGrnEntity.isActive.eq(true));
        //booleanBuilder.and(qPurchaseOrderEntity.isActive.eq(true).or(qPurchaseOrderEntity.isActive.isNull()));
        booleanBuilder.and(qConsignmentContractEntity.isActive.eq(true).or(qConsignmentContractEntity.isActive.isNull()));
        if (
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.ADMIN) &&
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.FCIM_ADMIN)
        ) {
            if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.QCER)) {
                booleanBuilder.and(qGrnEntity.status.ne(0));
            }
        }
        if (input.getFilter().getBplName() != null) {
            booleanBuilder.and(qGrnEntity.bplName.eq(input.getFilter().getBplName()));
        }
        if (input.getFilter().getProductCode() != null) {
            booleanBuilder.and(qGrnEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (input.getFilter().getProductName() != null) {
            booleanBuilder.and(qGrnEntity.productName.containsIgnoreCase(input.getFilter().getProductName().trim()));
        }
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(qGrnEntity.id.eq(input.getFilter().getId()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getGrnCode())) {
            booleanBuilder.and(qGrnEntity.grnCode.containsIgnoreCase(input.getFilter().getGrnCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getImportRequestCode())) {
            booleanBuilder.and(qGrnEntity.importRequestCode.containsIgnoreCase(input.getFilter().getImportRequestCode().trim()));
        }
        if (input.getFilter().getImportType() != null) {
            booleanBuilder.and(qGrnEntity.importType.eq(input.getFilter().getImportType()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qGrnEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getPoCode())) {
            booleanBuilder.and(qGrnEntity.poCode.containsIgnoreCase(input.getFilter().getPoCode().trim()));
        }
        if (input.getFilter().getDeliveryAt() != null) {
            booleanBuilder.and(qGrnEntity.deliveryAt.goe(startOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getDeliveryAt2() != null) {
            booleanBuilder.and(qGrnEntity.deliveryAt.loe(endOfDay(input.getFilter().getDeliveryAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getShipper())) {
            booleanBuilder.and(qGrnEntity.shipper.containsIgnoreCase(input.getFilter().getShipper().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getConsignmentContractCode())) {
            booleanBuilder.and(qGrnEntity.consignmentContractCode.containsIgnoreCase(input.getFilter().getConsignmentContractCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerCode())) {
            booleanBuilder.and(qCustomerEntity.customerCode.containsIgnoreCase(input.getFilter().getCustomerCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerName())) {
            booleanBuilder.and(qCustomerEntity.customerName.containsIgnoreCase(input.getFilter().getCustomerName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerAddress())) {
            booleanBuilder.and(qCustomerEntity.address.containsIgnoreCase(input.getFilter().getCustomerAddress()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerPhone())) {
            booleanBuilder.and(qCustomerEntity.customerPhone.containsIgnoreCase(input.getFilter().getCustomerPhone()));
        }
        if (input.getFilter().getContractCreatedAt() != null) {
            booleanBuilder.and(qConsignmentContractEntity.contractCreatedAt.goe(startOfDay(input.getFilter().getContractCreatedAt())));
        }
        if (input.getFilter().getContractCreatedAt2() != null) {
            booleanBuilder.and(qConsignmentContractEntity.contractCreatedAt.loe(endOfDay(input.getFilter().getContractCreatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getReturnReceiptCode())) {
            booleanBuilder.and(qGrnEntity.returnReceiptCode.containsIgnoreCase(input.getFilter().getReturnReceiptCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getSoCode())) {
            booleanBuilder.and(qGrnEntity.soCode.containsIgnoreCase(input.getFilter().getSoCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWoCode())) {
            booleanBuilder.and(qGrnEntity.woCode.containsIgnoreCase(input.getFilter().getWoCode()));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qGrnEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qGrnEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCreatedBy())) {
            booleanBuilder.and(qGrnEntity.createdBy.containsIgnoreCase(input.getFilter().getCreatedBy()));
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(qGrnEntity.updatedAt.goe(startOfDay(input.getFilter().getUpdatedAt())));
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(qGrnEntity.updatedAt.loe(endOfDay(input.getFilter().getUpdatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qGrnEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(qGrnEntity.status.eq(input.getFilter().getStatus()));
        }
        if (input.getFilter().getImportStatus() != null) {
            booleanBuilder.and(qGrnEntity.importStatus.eq(input.getFilter().getImportStatus()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getApproverCode())) {
            booleanBuilder.and(qGrnEntity.approverCode.containsIgnoreCase(input.getFilter().getApproverCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getApproverName())) {
            booleanBuilder.and(qGrnEntity.approverName.containsIgnoreCase(input.getFilter().getApproverName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getInventoryFormCode())) {
            booleanBuilder.and(qGrnEntity.inventoryFormCode.containsIgnoreCase(input.getFilter().getInventoryFormCode()));
        }
        if (input.getFilter().getImportAt() != null) {
            booleanBuilder.and(qGrnEntity.importAt.goe(startOfDay(input.getFilter().getImportAt())));
        }
        if (input.getFilter().getImportAt2() != null) {
            booleanBuilder.and(qGrnEntity.importAt.loe(endOfDay(input.getFilter().getImportAt2())));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (input.getSortProperty().equals("contractCreatedAt")) {
                fieldPath = Expressions.path(Object.class, qConsignmentContractEntity, input.getSortProperty());
            } else if (
                input.getSortProperty().equals("customerCode") ||
                input.getSortProperty().equals("customerName") ||
                input.getSortProperty().equals("customerAddress") ||
                input.getSortProperty().equals("customerPhone")
            ) {
                fieldPath = Expressions.path(Object.class, qCustomerEntity, input.getSortProperty());
            } else {
                fieldPath = Expressions.path(Object.class, qGrnEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder).orderBy(qGrnEntity.docDate.desc(), qGrnEntity.grnCode.asc());
        List<GrnDTO> list = query.fetch();

        return new PageImpl<>(list, pageable, query.fetchCount());
    }

    @Override
    public GrnDTO getDetail(String grnCode) {
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QPurchaseOrderEntity qPurchaseOrderEntity = QPurchaseOrderEntity.purchaseOrderEntity;
        QConsignmentContractEntity qConsignmentContractEntity = QConsignmentContractEntity.consignmentContractEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        QImportRequestEntity qImportRequestEntity = QImportRequestEntity.importRequestEntity;
        JPAQuery<GrnDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGrnDTO(
                    qGrnEntity.id,
                    qGrnEntity.grnCode,
                    qGrnEntity.importRequestCode,
                    qGrnEntity.importType,
                    qGrnEntity.warehouseCode,
                    qGrnEntity.poCode,
                    qImportRequestEntity.deliveryAt,
                    qGrnEntity.shipper,
                    qGrnEntity.consignmentContractCode,
                    qCustomerEntity.customerCode,
                    qCustomerEntity.customerName,
                    qCustomerEntity.address,
                    qCustomerEntity.customerPhone,
                    qConsignmentContractEntity.contractCreatedAt,
                    qGrnEntity.returnReceiptCode,
                    qGrnEntity.soCode,
                    qGrnEntity.woCode,
                    qGrnEntity.createdAt,
                    qGrnEntity.createdBy,
                    qGrnEntity.updatedAt,
                    qGrnEntity.note,
                    qGrnEntity.status,
                    qGrnEntity.approverCode,
                    qGrnEntity.approverName,
                    qGrnEntity.importAt,
                    qGrnEntity.importStatus,
                    qGrnEntity.productCode,
                    qGrnEntity.productName,
                    qGrnEntity.importTypeId,
                    qGrnEntity.vendorCode,
                    qGrnEntity.vendorName,
                    qGrnEntity.bplName,
                    qGrnEntity.docDate,
                    qGrnEntity.postDate
                )
            )
            .from(qGrnEntity)
            .leftJoin(qPurchaseOrderEntity)
            .on(qGrnEntity.poCode.equalsIgnoreCase(qPurchaseOrderEntity.poCode))
            .leftJoin(qConsignmentContractEntity)
            .on(qGrnEntity.consignmentContractCode.equalsIgnoreCase(qConsignmentContractEntity.consignmentContractCode))
            .leftJoin(qCustomerEntity)
            .on(qConsignmentContractEntity.customerCode.equalsIgnoreCase(qCustomerEntity.customerCode))
            .leftJoin(qImportRequestEntity)
            .on(qGrnEntity.importRequestCode.equalsIgnoreCase(qImportRequestEntity.importRequestCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qGrnEntity.isActive.eq(true))
            .and(qPurchaseOrderEntity.isActive.eq(true).or(qPurchaseOrderEntity.isActive.isNull()))
            .and(qConsignmentContractEntity.isActive.eq(true).or(qConsignmentContractEntity.isActive.isNull()))
            .and(qCustomerEntity.isActive.eq(true).or(qCustomerEntity.isActive.isNull()))
            .and(qGrnEntity.grnCode.equalsIgnoreCase(grnCode))
            .and(qGrnEntity.isActive.isTrue());
        query.where(booleanBuilder);
        return query.fetch().get(0);
    }

    @Override
    public Page<GrnMobileV1DTO> getListMobileV1(PageFilterInput<GrnMobileV1DTO> input, Pageable pageable) {
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<GrnMobileV1DTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGrnMobileV1DTO(
                    qGrnEntity.id,
                    qGrnEntity.grnCode,
                    qGrnEntity.importType,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qGrnEntity.createdAt,
                    qGrnEntity.createdBy,
                    qGrnEntity.updatedAt,
                    qGrnEntity.note,
                    qGrnEntity.importAt
                )
            )
            .from(qGrnEntity)
            .leftJoin(qWarehouseEntity)
            .on(qGrnEntity.warehouseCode.equalsIgnoreCase(qWarehouseEntity.warehouseCode));
        String common = input.getCommon();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qGrnEntity.importRequestCode
                    .containsIgnoreCase(common.trim())
                    .or(qWarehouseEntity.warehouseName.containsIgnoreCase(common.trim()))
                    .or(qGrnEntity.grnCode.containsIgnoreCase(common.trim()))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder
            .and(qGrnEntity.isActive.eq(true))
            .and(qWarehouseEntity.isActive.isTrue().or(qWarehouseEntity.isActive.isNull()))
            .and(qGrnEntity.status.ne(Constants.GRN_STATUS_DRAFT))
            .and(qGrnEntity.importStatus.ne(Constants.GRN_IMPORTED));
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(qGrnEntity.id.eq(input.getFilter().getId()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getGrnCode())) {
            booleanBuilder.and(qGrnEntity.grnCode.containsIgnoreCase(input.getFilter().getGrnCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getImportRequestCode())) {
            booleanBuilder.and(qGrnEntity.importRequestCode.containsIgnoreCase(input.getFilter().getImportRequestCode()));
        }
        if (input.getFilter().getImportType() != null) {
            booleanBuilder.and(qGrnEntity.importType.eq(input.getFilter().getImportType()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qGrnEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getShipper())) {
            booleanBuilder.and(qGrnEntity.shipper.containsIgnoreCase(input.getFilter().getShipper()));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qGrnEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qGrnEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCreatedBy())) {
            booleanBuilder.and(qGrnEntity.createdBy.containsIgnoreCase(input.getFilter().getCreatedBy()));
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(qGrnEntity.updatedAt.goe(startOfDay(input.getFilter().getUpdatedAt())));
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(qGrnEntity.updatedAt.loe(endOfDay(input.getFilter().getUpdatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qGrnEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (input.getFilter().getImportStatus() != null) {
            booleanBuilder.and(qGrnEntity.importStatus.eq(input.getFilter().getImportStatus()));
        }
        if (input.getFilter().getImportAt() != null) {
            booleanBuilder.and(qGrnEntity.importAt.goe(startOfDay(input.getFilter().getImportAt())));
        }
        if (input.getFilter().getImportAt2() != null) {
            booleanBuilder.and(qGrnEntity.importAt.loe(endOfDay(input.getFilter().getImportAt2())));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (input.getSortProperty().equals("warehouseCode") || input.getSortProperty().equals("warehouseName")) {
                fieldPath = Expressions.path(Object.class, qWarehouseEntity, input.getSortProperty());
            } else {
                fieldPath = Expressions.path(Object.class, qGrnEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<GrnMobileV1DTO> list = query.fetch();
        return new PageImpl<>(list, pageable, query.fetchCount());
    }

    @Override
    public Page<GdnMobileV1DTO> getGdnListMobileV1(PageFilterInput<GdnMobileV1DTO> input, Pageable pageable) {
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<GdnMobileV1DTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGdnMobileV1DTO(
                    qGdnEntity.id,
                    qGdnEntity.gdnCode,
                    qGdnEntity.exportType,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qGdnEntity.createdAt,
                    qGdnEntity.createdBy,
                    qGdnEntity.updatedAt,
                    qGdnEntity.note,
                    qGdnEntity.deliveryAt
                )
            )
            .from(qGdnEntity)
            .leftJoin(qWarehouseEntity)
            .on(qGdnEntity.warehouseCode.equalsIgnoreCase(qWarehouseEntity.warehouseCode));
        String common = input.getCommon();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qGdnEntity.exportRequestCode
                    .containsIgnoreCase(common.trim())
                    .or(qWarehouseEntity.warehouseName.containsIgnoreCase(common.trim()))
                    .or(qGdnEntity.gdnCode.containsIgnoreCase(common.trim()))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder
            .and(qGdnEntity.isActive.eq(true))
            .and(qWarehouseEntity.isActive.isTrue().or(qWarehouseEntity.isActive.isNull()))
            .and(qGdnEntity.status.ne(Constants.GDN_STATUS_DRAFT))
            .and(qGdnEntity.exportStatus.ne(Constants.GDN_STATUS_SIGNED));
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(qGdnEntity.id.eq(input.getFilter().getId()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getGdnCode())) {
            booleanBuilder.and(qGdnEntity.gdnCode.containsIgnoreCase(input.getFilter().getGdnCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getExportRequestCode())) {
            booleanBuilder.and(qGdnEntity.exportRequestCode.containsIgnoreCase(input.getFilter().getExportRequestCode()));
        }
        if (input.getFilter().getExportType() != null) {
            booleanBuilder.and(qGdnEntity.exportType.eq(input.getFilter().getExportType()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qGdnEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getShipper())) {
            booleanBuilder.and(qGdnEntity.shipperName.containsIgnoreCase(input.getFilter().getShipper()));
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
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qGdnEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (input.getFilter().getExportStatus() != null) {
            booleanBuilder.and(qGdnEntity.exportStatus.eq(input.getFilter().getExportStatus()));
        }
        if (input.getFilter().getDeliveryAt() != null) {
            booleanBuilder.and(qGdnEntity.deliveryAt.goe(startOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getDeliveryAt2() != null) {
            booleanBuilder.and(qGdnEntity.deliveryAt.loe(endOfDay(input.getFilter().getDeliveryAt2())));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (input.getSortProperty().equals("warehouseCode") || input.getSortProperty().equals("warehouseName")) {
                fieldPath = Expressions.path(Object.class, qWarehouseEntity, input.getSortProperty());
            } else {
                fieldPath = Expressions.path(Object.class, qGdnEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<GdnMobileV1DTO> list = query.fetch();
        return new PageImpl<>(list, pageable, query.fetchCount());
    }

    public GrnMobileV1DTO getDetailMobileV1(String code) {
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<GrnMobileV1DTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGrnMobileV1DTO(
                    qGrnEntity.id,
                    qGrnEntity.grnCode,
                    qGrnEntity.importType,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qGrnEntity.createdAt,
                    qGrnEntity.createdBy,
                    qGrnEntity.updatedAt,
                    qGrnEntity.note,
                    qGrnEntity.importAt
                )
            )
            .from(qGrnEntity)
            .leftJoin(qWarehouseEntity)
            .on(qGrnEntity.warehouseCode.equalsIgnoreCase(qWarehouseEntity.warehouseCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qGrnEntity.isActive.eq(true))
            .and(qWarehouseEntity.isActive.isTrue().or(qWarehouseEntity.isActive.isNull()))
            .and(qGrnEntity.status.ne(Constants.GRN_STATUS_DRAFT))
            .and(qGrnEntity.importStatus.ne(Constants.GRN_IMPORTED))
            .and(qGrnEntity.grnCode.equalsIgnoreCase(code));
        query.where(booleanBuilder);
        GrnMobileV1DTO storageRequest = query.fetch().get(0);
        return storageRequest;
    }

    @Override
    public GdnMobileV1DTO getGdnDetailMobileV1(String code) {
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<GdnMobileV1DTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QGdnMobileV1DTO(
                    qGdnEntity.id,
                    qGdnEntity.gdnCode,
                    qGdnEntity.exportType,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qGdnEntity.createdAt,
                    qGdnEntity.createdBy,
                    qGdnEntity.updatedAt,
                    qGdnEntity.note,
                    qGdnEntity.deliveryAt
                )
            )
            .from(qGdnEntity)
            .leftJoin(qWarehouseEntity)
            .on(qGdnEntity.warehouseCode.equalsIgnoreCase(qWarehouseEntity.warehouseCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qGdnEntity.isActive.eq(true))
            .and(qWarehouseEntity.isActive.isTrue().or(qWarehouseEntity.isActive.isNull()))
            .and(qGdnEntity.status.ne(Constants.GDN_STATUS_DRAFT))
            .and(qGdnEntity.exportStatus.ne(Constants.GDN_STATUS_SIGNED))
            .and(qGdnEntity.gdnCode.equalsIgnoreCase(code));
        query.where(booleanBuilder);
        GdnMobileV1DTO PickupRequest = query.fetch().get(0);
        return PickupRequest;
    }
}
