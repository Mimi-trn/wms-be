package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.LocationCustomRepository;
import com.facenet.wms.service.dto.LocationDTO;
import com.facenet.wms.service.dto.QLocationDTO;
import com.facenet.wms.service.dto.QStockDTO;
import com.facenet.wms.service.dto.StockDTO;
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
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public class LocationCustomRepositoryImpl implements LocationCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<LocationEntity> getLocation(PageFilterInput<LocationDTO> input, Pageable pageable) {
        LocationDTO locationDTO = input.getFilter();
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        JPAQuery<LocationEntity> query = new JPAQueryFactory(entityManager).select(qLocationEntity).from(qLocationEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qLocationEntity.isActive.isTrue());
        String common = input.getCommon();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qLocationEntity.locationCode
                    .containsIgnoreCase(common)
                    .or(qLocationEntity.description.containsIgnoreCase(common))
                    .or(qLocationEntity.locationName.containsIgnoreCase(common))
            );
        }
        if (locationDTO.getParent() != null) {
            booleanBuilder.and(qLocationEntity.parent.eq(locationDTO.getParent()));
        }
        if (locationDTO.getStoreId() != null) {
            booleanBuilder.and(qLocationEntity.storeId.eq(locationDTO.getStoreId()));
        }
        if (locationDTO.getHasChild() != null) {
            booleanBuilder.and(qLocationEntity.hasChild.eq(locationDTO.getHasChild()));
        }
        if (locationDTO.getIsLocked() != null) {
            booleanBuilder.and(qLocationEntity.isLocked.eq(locationDTO.getIsLocked()));
        }
        if (!StringUtils.isEmpty(locationDTO.getLocationCode())) {
            booleanBuilder.and(qLocationEntity.locationCode.containsIgnoreCase(locationDTO.getLocationCode()));
        }
        if (!StringUtils.isEmpty(locationDTO.getDescription())) {
            booleanBuilder.and(qLocationEntity.description.containsIgnoreCase(locationDTO.getDescription()));
        }
        if (!StringUtils.isEmpty(locationDTO.getLocationName())) {
            booleanBuilder.and(qLocationEntity.locationName.containsIgnoreCase(locationDTO.getLocationName()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qLocationEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        List<LocationEntity> result = query.where(booleanBuilder).fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    @Override
    public Page<LocationDTO> getTotalPrice() {
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<LocationDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QLocationDTO(
                    qLocationEntity.storeId,
                    qLocationPackageEntity.packageQuantity
                        .doubleValue()
                        .multiply(qPackageEntity.itemQuantity)
                        .multiply(qItemEntity.amount)
                        .sum()
                )
            )
            .from(qLocationEntity)
            .leftJoin(qLocationPackageEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qPackageEntity)
            .on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qLocationEntity.isActive.isTrue());
        booleanBuilder.and(qPackageEntity.isActive.isTrue());
        query.where(booleanBuilder).groupBy(qLocationEntity.storeId);
        List<LocationDTO> result = query.fetch();
        Pageable pageable = Pageable.unpaged();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    @Override
    public Page<LocationDTO> getSmallestLocation(PageFilterInput<LocationDTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());
        LocationDTO locationDTO = input.getFilter();
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<LocationDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QLocationDTO(
                    qLocationEntity.id,
                    qLocationEntity.locationCode,
                    qLocationEntity.locationName,
                    qLocationEntity.warehouseCode,
                    qWarehouseEntity.warehouseName
                )
            )
            .from(qLocationEntity)
            .join(qWarehouseEntity)
            .on(qWarehouseEntity.warehouseCode.eq(qLocationEntity.warehouseCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qLocationEntity.isActive.isTrue()).and(qLocationEntity.hasChild.isFalse());
        if (!StringUtils.isEmpty(locationDTO.getLocationCode())) {
            booleanBuilder.and(qLocationEntity.locationCode.containsIgnoreCase(locationDTO.getLocationCode().trim()));
        }
        if (!StringUtils.isEmpty(locationDTO.getLocationName())) {
            booleanBuilder.and(qLocationEntity.locationName.containsIgnoreCase(locationDTO.getLocationName().trim()));
        }
        if (!StringUtils.isEmpty(locationDTO.getLocationWarehouseCode())) {
            booleanBuilder.and(qLocationEntity.warehouseCode.containsIgnoreCase(locationDTO.getLocationWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(locationDTO.getLocationWarehouseName())) {
            booleanBuilder.and(qWarehouseEntity.warehouseName.containsIgnoreCase(locationDTO.getLocationWarehouseName().trim()));
        }

        if (!pageable.isUnpaged()) {
            query.offset(pageable.getOffset());
            query.limit(pageable.getPageSize());
        }

        List<LocationDTO> result = query.where(booleanBuilder).fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    @Override
    public Page<StockDTO> getStockInStore(PageFilterInput<StockDTO> input, Pageable pageable) {
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qStore = new QLocationEntity("store");
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qItemEntity.itemGroupId,
                    qStore.id,
                    qStore.locationCode,
                    qStore.locationName,
                    qItemEntity.description,
                    qItemEntity.uom,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qPackageEntity)
            .leftJoin(qItemEntity)
            .on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity)
            .on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qLocationEntity)
            .on(qLocationEntity.id.eq(qLocationPackageEntity.locationId))
            .leftJoin(qStore)
            .on(qLocationEntity.storeId.eq(qStore.id))
            .groupBy(qStore.id, qItemEntity.productCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qPackageEntity.isActive.eq(true));
        booleanBuilder.and(qItemEntity.isActive.eq(true));
        booleanBuilder.and(qLocationEntity.isActive.eq(true));
        booleanBuilder.and(qStore.isActive.eq(true));
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(input.getFilter().getItemName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qStore.locationCode.containsIgnoreCase(input.getFilter().getWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseName())) {
            booleanBuilder.and(qStore.locationName.containsIgnoreCase(input.getFilter().getWarehouseName().trim()));
        }
        if (input.getFilter().getWarehouseId() != null) {
            booleanBuilder.and(qStore.id.eq(input.getFilter().getWarehouseId()));
        }
        if (input.getFilter().getItemGroup() != null) {
            booleanBuilder.and(qItemEntity.itemGroupId.eq(input.getFilter().getItemGroup()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(input.getFilter().getUom().trim()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (input.getSortProperty().equals("warehouseName")) {
                fieldPath = Expressions.path(Object.class, qStore, "locationName");
            } else if (input.getSortProperty().equals("warehouseId")) {
                fieldPath = Expressions.path(Object.class, qStore, "id");
            } else {
                fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<StockDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
