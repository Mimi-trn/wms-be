package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.ExportRequestCustomRepository;
import com.facenet.wms.security.AuthoritiesConstants;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.ExportRequestDTO;
import com.facenet.wms.service.dto.QExportRequestDTO;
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
import java.time.*;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class ExportRequestCustomRepositoryImpl implements ExportRequestCustomRepository {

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
    public Page<ExportRequestDTO> getAll(PageFilterInput<ExportRequestDTO> input, Pageable pageable) {
        QExportRequestEntity qExportRequestEntity = QExportRequestEntity.exportRequestEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<ExportRequestDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QExportRequestDTO(
                    qExportRequestEntity.exportRequestId,
                    qExportRequestEntity.exportRequestCode,
                    qExportRequestEntity.exportType,
                    qExportRequestEntity.woCode,
                    qExportRequestEntity.startAt,
                    qExportRequestEntity.endAt,
                    qExportRequestEntity.status,
                    qExportRequestEntity.note,
                    qExportRequestEntity.createdAt,
                    qExportRequestEntity.createdBy,
                    qExportRequestEntity.updatedAt,
                    qExportRequestEntity.lotId,
                    qExportRequestEntity.lotNumber,
                    qExportRequestEntity.receiverCode,
                    qExportRequestEntity.receiverName,
                    qExportRequestEntity.soCode,
                    qExportRequestEntity.productCode,
                    qExportRequestEntity.productName,
                    qExportRequestEntity.customerName,
                    qExportRequestEntity.exportTypeId
                )
            )
            .from(qExportRequestEntity);
        String common = input.getCommon();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qExportRequestEntity.exportRequestCode
                    .containsIgnoreCase(common)
                    .or(qExportRequestEntity.warehouseCode.containsIgnoreCase(common))
                    .or(qExportRequestEntity.woCode.containsIgnoreCase(common))
                    .or(qExportRequestEntity.soCode.containsIgnoreCase(common))
                    .or(qExportRequestEntity.productCode.containsIgnoreCase(common))
                    .or(qExportRequestEntity.productName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qExportRequestEntity.isActive.eq(true));
        if (
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.ADMIN) &&
            !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.FCIM_ADMIN)
        ) {
            if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.KEEPER)) {
                booleanBuilder.and(qExportRequestEntity.status.ne(0));
            } else if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.QCER)) {
                booleanBuilder.and(qExportRequestEntity.exportType.in(1, 3));
            } else if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.SALER)) {
                booleanBuilder.and(qExportRequestEntity.exportType.in(2));
            }
        }
        if (!StringUtils.isEmpty(input.getFilter().getExportRequestCode())) {
            booleanBuilder.and(qExportRequestEntity.exportRequestCode.containsIgnoreCase(input.getFilter().getExportRequestCode().trim()));
        }
        if (input.getFilter().getExportType() != null) {
            booleanBuilder.and(qExportRequestEntity.exportType.eq(input.getFilter().getExportType()));
        }
        //        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
        //            booleanBuilder.and(
        //                qExportRequestEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode().trim())
        //            );
        //        }
        if (!StringUtils.isEmpty(input.getFilter().getLotId())) {
            booleanBuilder.and(qExportRequestEntity.soCode.containsIgnoreCase(input.getFilter().getLotId().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qExportRequestEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductName())) {
            booleanBuilder.and(qExportRequestEntity.productName.containsIgnoreCase(input.getFilter().getProductName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerCode())) {
            booleanBuilder.and(qCustomerEntity.customerCode.containsIgnoreCase(input.getFilter().getCustomerCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerName())) {
            booleanBuilder.and(qCustomerEntity.customerName.containsIgnoreCase(input.getFilter().getCustomerName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWoCode())) {
            booleanBuilder.and(qExportRequestEntity.woCode.containsIgnoreCase(input.getFilter().getWoCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getReceiverCode())) {
            booleanBuilder.and(qExportRequestEntity.receiverCode.containsIgnoreCase(input.getFilter().getReceiverCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerAddress())) {
            booleanBuilder.and(qCustomerEntity.address.containsIgnoreCase(input.getFilter().getCustomerAddress().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerPhone())) {
            booleanBuilder.and(qCustomerEntity.customerPhone.containsIgnoreCase(input.getFilter().getCustomerPhone().trim()));
        }
        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(qExportRequestEntity.status.eq(input.getFilter().getStatus()));
        }
        if (input.getFilter().getLotNumber() != null) {
            booleanBuilder.and(qExportRequestEntity.lotNumber.eq(input.getFilter().getStatus()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qExportRequestEntity.note.containsIgnoreCase(input.getFilter().getNote().trim()));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qExportRequestEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qExportRequestEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCreatedBy())) {
            booleanBuilder.and(qExportRequestEntity.createdBy.containsIgnoreCase(input.getFilter().getCreatedBy().trim()));
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(qExportRequestEntity.updatedAt.goe(startOfDay(input.getFilter().getUpdatedAt())));
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(qExportRequestEntity.updatedAt.loe(endOfDay(input.getFilter().getUpdatedAt2())));
        }
        if (input.getFilter().getStatusList() != null && !input.getFilter().getStatusList().isEmpty()) {
            booleanBuilder.and(qExportRequestEntity.status.in(input.getFilter().getStatusList()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getReceiverName())) {
            booleanBuilder.and(qExportRequestEntity.receiverName.containsIgnoreCase(input.getFilter().getReceiverName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getSoCode())) {
            booleanBuilder.and(qExportRequestEntity.soCode.containsIgnoreCase(input.getFilter().getSoCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (
                input.getSortProperty().equals("customerCode") ||
                input.getSortProperty().equals("customerName") ||
                input.getSortProperty().equals("customerAddress") ||
                input.getSortProperty().equals("customerPhone")
            ) {
                fieldPath = Expressions.path(Object.class, qCustomerEntity, input.getSortProperty());
            } else {
                fieldPath = Expressions.path(Object.class, qExportRequestEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<ExportRequestDTO> list = query.fetch();
        return new PageImpl<>(list, pageable, query.fetchCount());
    }

    @Override
    public ExportRequestDTO getExportRequestDetail(String exportRequestCode) {
        QExportRequestEntity qExportRequestEntity = QExportRequestEntity.exportRequestEntity;
        QCustomerEntity qCustomerEntity = QCustomerEntity.customerEntity;
        JPAQuery<ExportRequestDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QExportRequestDTO(
                    qExportRequestEntity.exportRequestId,
                    qExportRequestEntity.exportRequestCode,
                    qExportRequestEntity.exportType,
                    qExportRequestEntity.woCode,
                    qExportRequestEntity.startAt,
                    qExportRequestEntity.endAt,
                    qExportRequestEntity.status,
                    qExportRequestEntity.note,
                    qExportRequestEntity.createdAt,
                    qExportRequestEntity.createdBy,
                    qExportRequestEntity.updatedAt,
                    qExportRequestEntity.lotId,
                    qExportRequestEntity.lotNumber,
                    qExportRequestEntity.receiverCode,
                    qExportRequestEntity.receiverName,
                    qExportRequestEntity.soCode,
                    qExportRequestEntity.productCode,
                    qExportRequestEntity.productName,
                    qExportRequestEntity.customerName,
                    qExportRequestEntity.exportTypeId
                )
            )
            .from(qExportRequestEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qExportRequestEntity.isActive.eq(true))
            .and(qExportRequestEntity.exportRequestCode.containsIgnoreCase(exportRequestCode));
        query.where(booleanBuilder);
        ExportRequestDTO exportRequestDTO = query.fetch().get(0);
        return exportRequestDTO;
    }
}
