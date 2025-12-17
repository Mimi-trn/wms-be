package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.StockRepository;
import com.facenet.wms.repository.custom.ItemCustomRepository;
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
import jakarta.persistence.EntityManager;

import java.time.*;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class ItemCustomRepositoryImpl implements ItemCustomRepository {

    private final EntityManager entityManager;

    public ItemCustomRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Autowired
    private StockRepository stockRepository;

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
    public Page<ItemDTO> findItemForQrCode(PageFilterInput<ItemDTO> input, Pageable pageable) {
        ItemDTO filter = input.getFilter();
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        JPAQuery<ItemDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QItemDTO(
                    qItemEntity.id,
                    qItemEntity.productCode,
                    qPackageEntity.grnCode,
                    qItemEntity.itemName,
                    qItemEntity.description,
                    qItemEntity.uom,
                    qItemEntity.expiredDate,
                    qItemEntity.importDate
                )
            ).from(qItemEntity)
            .leftJoin(qPackageEntity).on(qItemEntity.id.eq(qPackageEntity.itemId));
            // .leftJoin(qGrnEntity).on(qPackageEntity.grnCode.eq(qGrnEntity.grnCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qItemEntity.status.eq(Constants.ITEM.STATUS_IMPORT_DONE))
            .and(qItemEntity.isActive.eq(true));
//            .and(qPackageEntity.grnCode.isNotNull())
//            .and(qPackageEntity.grnCode.isNotEmpty());
        String common = input.getCommon();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qItemEntity.productCode.containsIgnoreCase(common)
                    .or(qPackageEntity.grnCode.containsIgnoreCase(common))
                    .or(qItemEntity.itemName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (input.getFilter().getExpiredDate() != null) {
            booleanBuilder.and(
                qItemEntity.id.eq(input.getFilter().getId())
            );
        }
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(filter.getProductCode()));
        }
        if (!StringUtils.isEmpty(filter.getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(filter.getItemName()));
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qItemEntity.description.containsIgnoreCase(filter.getDescription()));
        }
        if (!StringUtils.isEmpty(filter.getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(filter.getUom()));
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
                qItemEntity.importDate.goe(startOfDay(input.getFilter().getImportDate()))
            );
        }
        if (input.getFilter().getImportDate2() != null) {
            booleanBuilder.and(
                qItemEntity.importDate.loe(endOfDay(input.getFilter().getImportDate2()))
            );
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.from(qItemEntity).where(booleanBuilder);
        List<ItemDTO> itemList = query.fetch();
        return new PageImpl<>(itemList, pageable, query.fetchCount());
    }

    @Override
    public Page<ItemEntity> findItemForContract(PageFilterInput<ItemDTO> input, Pageable pageable) {
        ItemDTO filter = input.getFilter();
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<ItemEntity> query = new JPAQueryFactory(entityManager).select(qItemEntity).from(qItemEntity);

        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qItemEntity.isActive.eq(true));

        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(filter.getProductCode()));
        }
        if (!StringUtils.isEmpty(filter.getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(filter.getItemName()));
        }
        if (!StringUtils.isEmpty(filter.getItemType())) {
            booleanBuilder.and(qItemEntity.itemType.containsIgnoreCase(filter.getItemType()));
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qItemEntity.description.containsIgnoreCase(filter.getDescription()));
        }
        if (!StringUtils.isEmpty(filter.getConsignmentContractCode())) {
            booleanBuilder.and(qItemEntity.consignmentContractCode.equalsIgnoreCase(filter.getConsignmentContractCode()));
        }
        if (!StringUtils.isEmpty(filter.getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(filter.getUom()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.from(qItemEntity).where(booleanBuilder);
        List<ItemEntity> itemList = query.fetch();
        return new PageImpl<>(itemList, pageable, query.fetchCount());
    }

    public Page<StockDTO> findStockImportHistoryByLogicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable) {
        StockDTO filter = input.getFilter();
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.id,
                    qItemEntity.productCode,
                    qPackageEntity.grnCode,
                    qItemEntity.itemName,
                    qItemEntity.itemGroupId,
                    qItemEntity.description,
                    qItemEntity.uom,
                    qItemEntity.expiredDate,
                    qPackageEntity.itemQuantity.multiply(qPackageEntity.importPackageQuantity).sum(),
                    qItemEntity.createdAt,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qGrnEntity.importType
                )
            ).from(qItemEntity)
            .leftJoin(qPackageEntity).on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity).on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity).on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse).on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .join(qGrnEntity).on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
            .leftJoin(qWarehouseEntity).on(qWarehouseEntity.warehouseCode.eq(qGrnEntity.warehouseCode))
            .groupBy(qPackageEntity.grnCode, qItemEntity.productCode, qLocationWarehouse.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qItemEntity.isActive.isTrue())
            .and(qGrnEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qWarehouseEntity.isActive.isTrue().and(qWarehouseEntity.status.eq(Constants.WAREHOUSE.STATUS.ACTIVE)));
        String common = input.getCommon();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qItemEntity.productCode.containsIgnoreCase(common)
                    .or(qItemEntity.itemName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (filter.getExpiredDate() != null) {
            booleanBuilder.and(
                qItemEntity.id.eq(input.getFilter().getId())
            );
        }
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.eq(filter.getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(filter.getWarehouseCode())) {
            booleanBuilder.and(qWarehouseEntity.warehouseCode.eq(filter.getWarehouseCode().trim()));
        }
        if (filter.getStartDate() != null) {
            booleanBuilder.and(
                qGrnEntity.importAt.goe(startOfDay(input.getFilter().getStartDate()))
            );
        }
        if (filter.getEndDate() != null) {
            booleanBuilder.and(
                qGrnEntity.importAt.loe(endOfDay(input.getFilter().getEndDate()))
            );
        }
        if (filter.getProductCodeList() != null && !filter.getProductCodeList().isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(filter.getProductList()));
        }
        if (filter.getWarehouseCodeList() != null && !filter.getWarehouseCodeList().isEmpty()) {
            booleanBuilder.and(qWarehouseEntity.warehouseCode.in(filter.getWarehouseCodeList()));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(
                qItemEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt()))
            );
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(
                qItemEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2()))
            );
        }
        return getStockDTOSByFilter(input, pageable, filter, qItemEntity, query, booleanBuilder);
    }

    @Override
    public Page<ItemDTO> getItemForInventory(PageFilterInput<ItemDTO> input, Pageable pageable) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<ItemDTO> query = new JPAQueryFactory(entityManager)
            .select(new QItemDTO(
                qItemEntity.id,
                qItemEntity.description,
                qItemEntity.itemName,
                qItemEntity.productCode,
                qItemEntity.uom,
                qItemEntity.remainQuantity,
                qItemEntity.inventoryRequestCode,
                qItemEntity.inventoryFormCode,
                qItemEntity.inventoryQuantity,
                qItemEntity.differenceQuantity,
                qItemEntity.inventoryStatus,
                qItemEntity.status
            ))
            .from(qItemEntity);
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qItemEntity.isActive.isTrue());
        booleanBuilder.and(qItemEntity.inventoryRequestCode.isNotNull());
        if (input.getFilter().getInventoryStatus() != null) {
            booleanBuilder.and(
                qItemEntity.inventoryStatus.eq(input.getFilter().getStatus())
            );
        }
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(
                qItemEntity.id.eq(input.getFilter().getId())
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(input.getFilter().getItemName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getDescription())) {
            booleanBuilder.and(qItemEntity.description.containsIgnoreCase(input.getFilter().getDescription()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(input.getFilter().getUom()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getInventoryRequestCode())) {
            booleanBuilder.and(qItemEntity.inventoryRequestCode.containsIgnoreCase(input.getFilter().getInventoryRequestCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getInventoryFormCode())) {
            booleanBuilder.and(qItemEntity.inventoryFormCode.containsIgnoreCase(input.getFilter().getInventoryFormCode()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<ItemDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    /**
     * Lấy các bản ghi item nhóm theo mã hàng hóa, id kho vật lý
     *
     * @param input
     * @param pageable
     * @return
     */
    public Page<StockDTO> findStockImportHistoryByPhysicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable) {
        StockDTO filter = input.getFilter();
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;

        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.id,
                    qItemEntity.productCode,
                    qPackageEntity.grnCode,
                    qItemEntity.itemName,
                    qItemEntity.itemGroupId,
                    qItemEntity.description,
                    qItemEntity.uom,
                    qItemEntity.expiredDate,
                    qPackageEntity.itemQuantity.multiply(qPackageEntity.importPackageQuantity).sum(),
                    qItemEntity.createdAt,
                    qLocationWarehouse.locationCode,
                    qLocationWarehouse.locationName,
                    qGrnEntity.importType
                )
            ).from(qItemEntity)
            .leftJoin(qPackageEntity).on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity).on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .join(qLocationEntity).on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .join(qLocationWarehouse).on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .join(qGrnEntity).on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .groupBy(qPackageEntity.grnCode, qItemEntity.productCode, qLocationWarehouse.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qItemEntity.isActive.eq(true))
            .and(qGrnEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()));
        String common = input.getCommon();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qItemEntity.productCode.containsIgnoreCase(common)
                    .or(qItemEntity.itemName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (filter.getExpiredDate() != null) {
            booleanBuilder.and(
                qItemEntity.id.eq(input.getFilter().getId())
            );
        }
        if (filter.getStartDate() != null) {
            booleanBuilder.and(
                qGrnEntity.importAt.goe(startOfDay(input.getFilter().getStartDate()))
            );
        }
        if (filter.getEndDate() != null) {
            booleanBuilder.and(
                qGrnEntity.importAt.loe(endOfDay(input.getFilter().getEndDate()))
            );
        }
        if (filter.getProductCodeList() != null && !filter.getProductCodeList().isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(filter.getProductCodeList()));
        }
        if (filter.getProductList() != null && !filter.getProductList().isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(filter.getProductList()));
        }
        if (filter.getLocationWarehouseList() != null && !filter.getLocationWarehouseList().isEmpty()) {
            booleanBuilder.and(qLocationWarehouse.locationCode.in(filter.getLocationWarehouseList()));
        }
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.eq(filter.getProductCode()));
        }
        if (!StringUtils.isEmpty(filter.getLocationWarehouseCode())) {
            booleanBuilder.and(qLocationWarehouse.locationCode.eq(filter.getLocationWarehouseCode()));
        }
        return getStockDTOSByFilter(input, pageable, filter, qItemEntity, query, booleanBuilder);
    }

    private Page<ItemDTO> getItemDTOS(PageFilterInput<ItemDTO> input, Pageable pageable, ItemDTO filter, QItemEntity qItemEntity, JPAQuery<ItemDTO> query, BooleanBuilder booleanBuilder) {
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(filter.getProductCode()));
        }
        if (!StringUtils.isEmpty(filter.getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(filter.getItemName()));
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qItemEntity.description.containsIgnoreCase(filter.getDescription()));
        }
        if (!StringUtils.isEmpty(filter.getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(filter.getUom()));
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
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.from(qItemEntity).where(booleanBuilder);
        List<ItemDTO> itemList = query.fetch();
        return new PageImpl<>(itemList, pageable, query.fetchCount());
    }

    private Page<StockDTO> getStockDTOSByFilter(PageFilterInput<StockDTO> input, Pageable pageable, StockDTO filter, QItemEntity qItemEntity, JPAQuery<StockDTO> query, BooleanBuilder booleanBuilder) {
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(filter.getProductCode()));
        }
        if (!StringUtils.isEmpty(filter.getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(filter.getItemName()));
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qItemEntity.description.containsIgnoreCase(filter.getDescription()));
        }
        if (!StringUtils.isEmpty(filter.getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(filter.getUom()));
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
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.from(qItemEntity).where(booleanBuilder);
        List<StockDTO> itemList = query.fetch();
        return new PageImpl<>(itemList, pageable, query.fetchCount());
    }

    public Page<StockDTO> findAllStockProductCode(PageFilterInput<StockDTO> input, Pageable pageable) {
        StockDTO filter = input.getFilter();
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        JPAQuery<GrnEntity> subquery = new JPAQuery<>(entityManager)
            .select(qGrnEntity)
            .from(qGrnEntity)
            .leftJoin(qPackageEntity).on(qGrnEntity.grnCode.eq(qPackageEntity.grnCode))
            .where(qPackageEntity.itemId.eq(qItemEntity.id)
                .and(qGrnEntity.isActive.isTrue()));
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode,
                    qItemEntity.itemName
                )
            ).from(qItemEntity)
            .groupBy(qItemEntity.productCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
//            .and(qItemEntity.consignmentContractCode.isNull())
            .and(qItemEntity.isActive.isTrue())
            .and(subquery.exists());
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        return getStockDTOSByFilter(input, pageable, filter, qItemEntity, query, booleanBuilder);
    }

    public List<ApsMksItemsDTO> getFinalQcQuantity(List<String> productCodeList) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<ApsMksItemsDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QApsMksItemsDTO(
                    qItemEntity.productCode,
                    qItemEntity.requestQuantity.sum()
                )
            ).from(qItemEntity)
            .groupBy(qItemEntity.productCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qItemEntity.importRequestCode.containsIgnoreCase("YCNKQMS-FCIM-"))
            .and(qItemEntity.isActive.isTrue());
        if (productCodeList != null && !productCodeList.isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(productCodeList));
        }
        query.where(booleanBuilder);
        return query.fetch();
    }
}
