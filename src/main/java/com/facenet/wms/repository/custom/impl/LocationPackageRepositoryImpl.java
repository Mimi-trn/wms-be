package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.LocationPackageCustomRepository;
import com.facenet.wms.service.dto.LocationPackageDTO;
import com.facenet.wms.service.dto.QLocationPackageDTO;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.*;
import java.util.List;

public class LocationPackageRepositoryImpl implements LocationPackageCustomRepository {
    @PersistenceContext
    EntityManager entityManager;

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
    public Page<LocationPackageDTO> getAll(PageFilterInput<LocationPackageDTO> input, Pageable pageable) {
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationEntity qLocationEntity1 = new QLocationEntity("locationWarehouse");
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationWarehouseEntity qLocationWarehouseEntity = QLocationWarehouseEntity.locationWarehouseEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<LocationPackageDTO> query = new JPAQueryFactory(entityManager)
            .select(new QLocationPackageDTO(
                qLocationPackageEntity.id,
                qLocationPackageEntity.packageId,
                qPackageEntity.grnCode,
                qItemEntity.productCode,
                qItemEntity.itemName,
                qLocationEntity1.locationCode,
                qLocationEntity1.locationName,
                qItemEntity.itemType,
                qItemEntity.uom,
                qGrnEntity.importAt,
                qItemEntity.expiredDate,
                (qLocationPackageEntity.packageQuantity.subtract(qLocationPackageEntity.packageHoldQuantity)).doubleValue().multiply(qPackageEntity.itemQuantity),
                //Số lượng khả dụng
                qLocationPackageEntity.packageQuantity.subtract(qLocationPackageEntity.packageHoldQuantity),
                qPackageEntity.itemQuantity,
                qLocationPackageEntity.packageHoldQuantity,
                qLocationEntity.id,
                qLocationEntity.locationCode,
                qLocationEntity.locationName,
                qLocationEntity.description,
                qItemEntity.productCode,
                qWarehouseEntity.warehouseCode,
                qWarehouseEntity.warehouseName
            ))
            .from(qLocationPackageEntity)
            .leftJoin(qPackageEntity).on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qGrnEntity).on(qPackageEntity.grnCode.eq(qGrnEntity.grnCode))
            .leftJoin(qItemEntity).on(qPackageEntity.itemId.eq(qItemEntity.id))
            .leftJoin(qLocationEntity).on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationEntity1).on(qLocationEntity.storeId.eq(qLocationEntity1.id))
            .leftJoin(qLocationWarehouseEntity).on(qLocationPackageEntity.locationId.eq(qLocationWarehouseEntity.locationId))
            .leftJoin(qWarehouseEntity).on(qGrnEntity.warehouseCode.equalsIgnoreCase(qWarehouseEntity.warehouseCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder()
            .and(qPackageEntity.isActive.isTrue())
            .and(qLocationEntity.isActive.isTrue())
            .and(qLocationEntity1.isActive.isTrue())
            .and(qItemEntity.isActive.isTrue())
            .and(qLocationPackageEntity.packageQuantity.gt(0))
            .and(qItemEntity.consignmentContractCode.isNull());
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        String common = input.getCommon();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qItemEntity.productCode.containsIgnoreCase(common)
                    .or(qItemEntity.uom.containsIgnoreCase(common))
                    .or(qItemEntity.itemName.containsIgnoreCase(common)
                        .or(qLocationEntity.locationCode.containsIgnoreCase(common))
                        .or(qLocationEntity.description.containsIgnoreCase(common)))
            );
        }
        if (input.getFilter().getExpiredDate() != null) {
            booleanBuilder.and(
                qItemEntity.expiredDate.goe(startOfDay(input.getFilter().getExpiredDate()))
            );
        }
        if (input.getFilter().getExpiredDate2() != null) {
            booleanBuilder.and(
                qItemEntity.expiredDate.loe(endOfDay(input.getFilter().getExpiredDate2()))
            );
        }
        if (input.getFilter().getImportDate() != null) {
            booleanBuilder.and(
                qItemEntity.expiredDate.goe(startOfDay(input.getFilter().getImportDate()))
            );
        }
        if (input.getFilter().getImportDate2() != null) {
            booleanBuilder.and(
                qItemEntity.expiredDate.loe(endOfDay(input.getFilter().getImportDate2()))
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(input.getFilter().getProductName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(input.getFilter().getUom()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getLocationCode())) {
            booleanBuilder.and(qLocationEntity.locationCode.containsIgnoreCase(input.getFilter().getLocationCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getLocationDesc())) {
            booleanBuilder.and(qLocationEntity.description.containsIgnoreCase(input.getFilter().getLocationDesc()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getLocationName())) {
            booleanBuilder.and(qLocationEntity.locationName.containsIgnoreCase(input.getFilter().getLocationName()));
        }
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(qLocationPackageEntity.id.eq(input.getFilter().getId()));
        }
        if (input.getFilter().getLocationId() != null) {
            booleanBuilder.and(qLocationEntity.id.eq(input.getFilter().getLocationId()));
        }
        if (input.getFilter().getPackageId() != null) {
            booleanBuilder.and(qLocationPackageEntity.packageId.eq(input.getFilter().getPackageId()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getLocationWarehouseCode())) {
            booleanBuilder.and(qLocationEntity1.locationCode.containsIgnoreCase(input.getFilter().getLocationWarehouseCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getLocationWarehouseName())) {
            booleanBuilder.and(qLocationEntity1.locationName.containsIgnoreCase(input.getFilter().getLocationWarehouseName()));
        }
        if (input.getFilter().getPackageQuantity() != null) {
            booleanBuilder.and(qLocationPackageEntity.packageQuantity.eq(input.getFilter().getPackageQuantity()));
        }
        if (input.getFilter().getItemQuantity() != null) {
            booleanBuilder.and(qPackageEntity.itemQuantity.eq(input.getFilter().getItemQuantity()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getGrnCode())) {
            booleanBuilder.and(qPackageEntity.grnCode.containsIgnoreCase(input.getFilter().getGrnCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemType())) {
            booleanBuilder.and(qItemEntity.itemType.containsIgnoreCase(input.getFilter().getItemType()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qGrnEntity.warehouseCode.equalsIgnoreCase(input.getFilter().getWarehouseCode()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            if (input.getSortProperty().equalsIgnoreCase("locationCode")
                || input.getSortProperty().equalsIgnoreCase("locationName")
                || input.getSortProperty().equalsIgnoreCase("description")){
                Path<Object> fieldPath = Expressions.path(Object.class, qLocationEntity, input.getSortProperty());
                if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                    query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
                } else {
                    query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
                }
            } else if (input.getSortProperty().equalsIgnoreCase("locationWarehouseCode")
                || input.getSortProperty().equalsIgnoreCase("locationWarehouseName")) {
                Path<Object> fieldPath = Expressions.path(Object.class, qLocationEntity1, input.getSortProperty());
            } else if (input.getSortProperty().equalsIgnoreCase("packageQuantity")) {
                Path<Object> fieldPath = Expressions.path(Object.class, qLocationPackageEntity, input.getSortProperty());
            } else if (input.getSortProperty().equalsIgnoreCase("itemQuantity")) {
                Path<Object> fieldPath = Expressions.path(Object.class, qPackageEntity, input.getSortProperty());
            } else {
                Path<Object> fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
                if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                    query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
                } else {
                    query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
                }
            }
        }
        query.where(booleanBuilder);
        List<LocationPackageDTO> result = query.fetch();
        return new PageImpl<LocationPackageDTO>(result, pageable, query.fetchCount());
    }

    @Override
    public List<LocationPackageDTO> getListByPackageId( Integer packageId) {
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationEntity qLocationEntity1 = new QLocationEntity("locationWarehouse");
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;;
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<LocationPackageDTO> query = new JPAQueryFactory(entityManager)
            .select(new QLocationPackageDTO(
                qLocationPackageEntity.id,
                qLocationEntity1.locationCode,
                qLocationEntity1.locationName,
                qLocationEntity.id,
                qLocationEntity.locationCode,
                qLocationEntity.locationName,
                qLocationPackageEntity.importPackageQuantity
            ))
            .from(qLocationPackageEntity)
            .leftJoin(qLocationEntity).on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationEntity1).on(qLocationEntity.storeId.eq(qLocationEntity1.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qLocationEntity.isActive.isTrue())
            .and(qLocationEntity1.isActive.isTrue())
            .and(qLocationPackageEntity.packageId.eq(packageId));
        query.where(booleanBuilder);
        return query.fetch();
    }

    @Override
    public List<LocationPackageDTO> getListLocationSAP(String grnCode, Integer packageId) {
        QWmsOpdnOign qWmsOpdnOign = QWmsOpdnOign.wmsOpdnOign;
        JPAQuery<LocationPackageDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QLocationPackageDTO(
                    qWmsOpdnOign.whsCode,
                    qWmsOpdnOign.whsCode,
                    qWmsOpdnOign.packageQuantity
                )
            )
            .from(qWmsOpdnOign);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qWmsOpdnOign.is_active.isTrue())
            .and(qWmsOpdnOign.grnCode.containsIgnoreCase(grnCode))
            .and(qWmsOpdnOign.wmsOpdnOignId.lineNum.eq(packageId));
        query.where(booleanBuilder);

        return query.fetch();
    }
}
