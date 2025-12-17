package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.ImportRequestCustomRepository;
import com.facenet.wms.security.AuthoritiesConstants;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.QWmsImportRequestDTO;
import com.facenet.wms.service.dto.WmsImportRequestDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.utils.Constants;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.*;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.*;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class ImportRequestCustomImpl implements ImportRequestCustomRepository {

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
    public Page<WmsImportRequestDTO> getAll(
        PageFilterInput<WmsImportRequestDTO> input,
        Pageable pageable,
        Boolean isProcess,
        Integer type
    ) {
        QImportRequestEntity qImportRequestEntity = QImportRequestEntity.importRequestEntity;
        QConsignmentContractEntity qConsignmentContractEntity = QConsignmentContractEntity.consignmentContractEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<WmsImportRequestDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QWmsImportRequestDTO(
                    qImportRequestEntity.id,
                    qImportRequestEntity.importRequestCode,
                    qImportRequestEntity.importType,
                    //qImportRequestEntity.warehouseCode,
                    qImportRequestEntity.poCode,
                    qImportRequestEntity.deliveryAt,
                    qImportRequestEntity.shipper,
                    qImportRequestEntity.consignmentContractCode,
                    qConsignmentContractEntity.contractCreatedAt,
                    qImportRequestEntity.numberOfWarehouse,
                    qImportRequestEntity.returnReceiptCode,
                    qImportRequestEntity.soCode,
                    qImportRequestEntity.woCode,
                    qImportRequestEntity.startAt,
                    qImportRequestEntity.endAt,
                    qImportRequestEntity.createdAt,
                    qImportRequestEntity.createdBy,
                    qImportRequestEntity.updatedAt,
                    qImportRequestEntity.note,
                    qImportRequestEntity.status,
                    qImportRequestEntity.totalLotNumber,
                    qImportRequestEntity.requestExpirationDate,
                    qImportRequestEntity.productCode,
                    qImportRequestEntity.productName,
                    qImportRequestEntity.customerName,
                    qImportRequestEntity.vendorName,
                    qImportRequestEntity.importTypeId,
                    qImportRequestEntity.bplName
                )
            )
            .from(qImportRequestEntity)
            .leftJoin(qConsignmentContractEntity)
            .on(qImportRequestEntity.consignmentContractCode.equalsIgnoreCase(qConsignmentContractEntity.consignmentContractCode));
        //            .leftJoin(qCustomerEntity)
        //            .on(qConsignmentContractEntity.customerCode.equalsIgnoreCase(qCustomerEntity.customerCode));
        String common = input.getCommon().trim();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qImportRequestEntity.importRequestCode
                    .containsIgnoreCase(common.trim())
                    .or(qImportRequestEntity.warehouseCode.containsIgnoreCase(common.trim()))
                    .or(qImportRequestEntity.poCode.containsIgnoreCase(common.trim()))
                    .or(qImportRequestEntity.consignmentContractCode.containsIgnoreCase(common.trim()))
                    .or(qImportRequestEntity.soCode.containsIgnoreCase(common.trim()))
                    .or(qImportRequestEntity.productCode.containsIgnoreCase(common.trim()))
                    .or(qImportRequestEntity.productName.containsIgnoreCase(common.trim()))

            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qImportRequestEntity.isActive.eq(true));
        booleanBuilder.and(qConsignmentContractEntity.isActive.eq(true).or(qConsignmentContractEntity.isActive.isNull()));
        if (type == 1) { //1: Yêu cầu iqc
            booleanBuilder
                .and(
                    qImportRequestEntity.status.in(
                        Constants.IQC.STATUS_DRAFT,
                        Constants.IQC.STATUS_SENT,
                        Constants.IQC.STATUS_REFUSE,
                        Constants.IQC.STATUS_QCING,
                        Constants.IMPORT_REQUEST.STATUS_NEW,
                        Constants.IMPORT_REQUEST.STATUS_WAIT_TO_HANDLE,
                        Constants.IMPORT_REQUEST.STATUS_HANDLING,
                        Constants.IMPORT_REQUEST.STATUS_REFUSE_IMPORT,
                        Constants.IMPORT_REQUEST.STATUS_IMPORTING,
                        Constants.IMPORT_REQUEST.STATUS_COMPLETE
                    )
                )
                .and(qImportRequestEntity.importType.in(Constants.IMPORT_TYPE_PURCHASE));
        } else if (type == 2) { //2: Yêu cầu nhập kho
            booleanBuilder
                .and(
                    qImportRequestEntity.status.in(
                        Constants.IMPORT_REQUEST.STATUS_NEW,
                        Constants.IMPORT_REQUEST.STATUS_WAIT_TO_HANDLE,
                        Constants.IMPORT_REQUEST.STATUS_HANDLING,
                        Constants.IMPORT_REQUEST.STATUS_REFUSE_IMPORT,
                        Constants.IMPORT_REQUEST.STATUS_IMPORTING,
                        Constants.IMPORT_REQUEST.STATUS_COMPLETE
                    )
                )
                .or(
                    qImportRequestEntity.status
                        .eq(Constants.IMPORT_REQUEST.STATUS_DRAFT)
                        .and(
                            qImportRequestEntity.importType.in(
                                Constants.IMPORT_TYPE_PRODUCT,
                                Constants.IMPORT_TYPE_SURPLUS_MATERIAL,
                                Constants.IMPORT_TYPE_CONSIGNMENT,
                                Constants.IMPORT_TYPE_FAULT,
                                Constants.IMPORT_TYPE_OTHER
                            )
                        )
                );
        }
        if (
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.ADMIN) &&
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.FCIM_ADMIN)
        ) {
            if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.SALER)) {
                booleanBuilder.and(qImportRequestEntity.importType.in(Constants.IMPORT_TYPE_CONSIGNMENT, Constants.IMPORT_TYPE_FAULT));
            }
            if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.BUYER)) {
                booleanBuilder.and(qImportRequestEntity.importType.in(Constants.IMPORT_TYPE_PURCHASE, Constants.IMPORT_TYPE_OTHER));
            }
        }
        if (isProcess) { //Danh sách iqc thất bại
            QItemEntity qItemEntity = QItemEntity.itemEntity;
            JPAQuery<ItemEntity> queryItem = new JPAQueryFactory(entityManager)
                .selectFrom(qItemEntity)
                .where(
                    qItemEntity.importRequestCode.equalsIgnoreCase(qImportRequestEntity.importRequestCode).and(qItemEntity.status.eq(3))
                );
            booleanBuilder.and(qImportRequestEntity.status.in(1, 5, 6, 7, 8)).and(queryItem.exists());
        }
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(qImportRequestEntity.id.eq(input.getFilter().getId()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qImportRequestEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductName())) {
            booleanBuilder.and(qImportRequestEntity.productName.containsIgnoreCase(input.getFilter().getProductName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getImportRequestCode())) {
            booleanBuilder.and(qImportRequestEntity.importRequestCode.containsIgnoreCase(input.getFilter().getImportRequestCode().trim()));
        }
        if (input.getFilter().getImportType() != null) {
            booleanBuilder.and(qImportRequestEntity.importType.eq(input.getFilter().getImportType()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qImportRequestEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getPoCode())) {
            booleanBuilder.and(qImportRequestEntity.poCode.containsIgnoreCase(input.getFilter().getPoCode()));
        }
        if (input.getFilter().getDeliveryAt() != null) {
            booleanBuilder.and(qImportRequestEntity.deliveryAt.goe(startOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getDeliveryAt2() != null) {
            booleanBuilder.and(qImportRequestEntity.deliveryAt.loe(endOfDay(input.getFilter().getDeliveryAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getShipper())) {
            booleanBuilder.and(qImportRequestEntity.shipper.containsIgnoreCase(input.getFilter().getShipper()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getConsignmentContractCode())) {
            booleanBuilder.and(
                qImportRequestEntity.consignmentContractCode.containsIgnoreCase(input.getFilter().getConsignmentContractCode())
            );
        }
        if (input.getFilter().getContractCreatedAt() != null) {
            booleanBuilder.and(qConsignmentContractEntity.contractCreatedAt.goe(startOfDay(input.getFilter().getContractCreatedAt())));
        }
        if (input.getFilter().getContractCreatedAt2() != null) {
            booleanBuilder.and(qConsignmentContractEntity.contractCreatedAt.loe(endOfDay(input.getFilter().getContractCreatedAt2())));
        }
        if (input.getFilter().getNumberOfWarehouse() != null) {
            booleanBuilder.and(qImportRequestEntity.numberOfWarehouse.eq(input.getFilter().getNumberOfWarehouse()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getReturnReceiptCode())) {
            booleanBuilder.and(qImportRequestEntity.returnReceiptCode.containsIgnoreCase(input.getFilter().getReturnReceiptCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getSoCode())) {
            booleanBuilder.and(qImportRequestEntity.soCode.containsIgnoreCase(input.getFilter().getSoCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWoCode())) {
            booleanBuilder.and(qImportRequestEntity.woCode.containsIgnoreCase(input.getFilter().getWoCode()));
        }
        if (input.getFilter().getStartAt() != null) {
            booleanBuilder.and(qImportRequestEntity.startAt.loe(endOfDay(input.getFilter().getStartAt())));
        }
        if (input.getFilter().getStartAt2() != null) {
            booleanBuilder.and(qImportRequestEntity.startAt.goe(startOfDay(input.getFilter().getStartAt2())));
        }
        if (input.getFilter().getEndAt() != null) {
            booleanBuilder.and(qImportRequestEntity.endAt.loe(endOfDay(input.getFilter().getEndAt())));
        }
        if (input.getFilter().getEndAt2() != null) {
            booleanBuilder.and(qImportRequestEntity.endAt.goe(startOfDay(input.getFilter().getEndAt2())));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qImportRequestEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qImportRequestEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCreatedBy())) {
            booleanBuilder.and(qImportRequestEntity.createdBy.containsIgnoreCase(input.getFilter().getCreatedBy()));
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(qImportRequestEntity.updatedAt.goe(startOfDay(input.getFilter().getUpdatedAt())));
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(qImportRequestEntity.updatedAt.loe(endOfDay(input.getFilter().getUpdatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qImportRequestEntity.note.containsIgnoreCase(input.getFilter().getNote()));
        }
        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(qImportRequestEntity.status.eq(input.getFilter().getStatus()));
        }
        if (input.getFilter().getRequestExpirationDate() != null) {
            booleanBuilder.and(qImportRequestEntity.requestExpirationDate.goe(startOfDay(input.getFilter().getRequestExpirationDate())));
        }
        if (input.getFilter().getRequestExpirationDate2() != null) {
            booleanBuilder.and(qImportRequestEntity.requestExpirationDate.loe(endOfDay(input.getFilter().getRequestExpirationDate2())));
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
                fieldPath = Expressions.path(Object.class, qImportRequestEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<WmsImportRequestDTO> list = query.fetch();
        return new PageImpl<>(list, pageable, query.fetchCount());
    }

    @Override
    public WmsImportRequestDTO getImportRequestDetail(String importRequestCode) {
        QImportRequestEntity qImportRequestEntity = QImportRequestEntity.importRequestEntity;
        QConsignmentContractEntity qConsignmentContractEntity = QConsignmentContractEntity.consignmentContractEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<WmsImportRequestDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QWmsImportRequestDTO(
                    qImportRequestEntity.id,
                    qImportRequestEntity.importRequestCode,
                    qImportRequestEntity.importType,
                    qImportRequestEntity.poCode,
                    qImportRequestEntity.deliveryAt,
                    qImportRequestEntity.shipper,
                    qImportRequestEntity.consignmentContractCode,
                    qConsignmentContractEntity.contractCreatedAt,
                    qImportRequestEntity.numberOfWarehouse,
                    qImportRequestEntity.returnReceiptCode,
                    qImportRequestEntity.soCode,
                    qImportRequestEntity.woCode,
                    qImportRequestEntity.startAt,
                    qImportRequestEntity.endAt,
                    qImportRequestEntity.createdAt,
                    qImportRequestEntity.createdBy,
                    qImportRequestEntity.updatedAt,
                    qImportRequestEntity.note,
                    qImportRequestEntity.status,
                    qImportRequestEntity.totalLotNumber,
                    qImportRequestEntity.requestExpirationDate,
                    qImportRequestEntity.productCode,
                    qImportRequestEntity.productName,
                    qImportRequestEntity.customerName,
                    qImportRequestEntity.vendorName,
                    qImportRequestEntity.importTypeId,
                    qImportRequestEntity.bplName
                )
            )
            .from(qImportRequestEntity)
            .leftJoin(qConsignmentContractEntity)
            .on(qImportRequestEntity.consignmentContractCode.equalsIgnoreCase(qConsignmentContractEntity.consignmentContractCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qImportRequestEntity.isActive.eq(true))
            .and(qConsignmentContractEntity.isActive.eq(true).or(qConsignmentContractEntity.isActive.isNull()))
            //            .and(qCustomerEntity.isActive.eq(true).or(qCustomerEntity.isActive.isNull()))
            .and(qImportRequestEntity.importRequestCode.equalsIgnoreCase(importRequestCode));
        if (
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.ADMIN) &&
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.FCIM_ADMIN)
        ) {}
        query.where(booleanBuilder);
        WmsImportRequestDTO importRequestDTO = query.fetch().get(0);
        return importRequestDTO;
    }
}
