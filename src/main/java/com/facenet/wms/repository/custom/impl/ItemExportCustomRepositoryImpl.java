package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.ItemExportCustomRepository;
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
import jakarta.persistence.PersistenceContext;
import java.time.*;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class ItemExportCustomRepositoryImpl implements ItemExportCustomRepository {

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
    public List<ItemExportDTO> getAllItemProductByExportRequestCode(String exportRequestCode) {
        QItemExportEntity qItemExportEntity = QItemExportEntity.itemExportEntity;
        QWoProductExportEntity qWoProductExportEntity = QWoProductExportEntity.woProductExportEntity;
        JPAQuery<ItemExportDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QItemExportDTO(
                    qItemExportEntity.id,
                    qWoProductExportEntity.productCode,
                    qWoProductExportEntity.woCode,
                    qItemExportEntity.exportRequestCode,
                    qWoProductExportEntity.soCode,
                    qWoProductExportEntity.itemName,
                    qWoProductExportEntity.description,
                    qWoProductExportEntity.itemGroup,
                    qWoProductExportEntity.quantity,
                    qItemExportEntity.note,
                    qWoProductExportEntity.uom,
                    qItemExportEntity.productId,
                    qItemExportEntity.stockId,
                    qItemExportEntity.createdAt,
                    qItemExportEntity.createdBy,
                    qItemExportEntity.updatedAt,
                    qItemExportEntity.updatedBy,
                    qItemExportEntity.warehouseCode
                )
            )
            .from(qItemExportEntity)
            .join(qWoProductExportEntity)
            .on(qItemExportEntity.productId.eq(qWoProductExportEntity.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qItemExportEntity.isActive.eq(true))
            .and(qWoProductExportEntity.isActive.isTrue().or(qWoProductExportEntity.isActive.isNull()))
            .and(qItemExportEntity.exportRequestCode.eq(exportRequestCode));
        query.where(booleanBuilder);
        return query.fetch();
    }

    @Override
    public List<ItemExportDTO> getAllItemMaterialByExportRequestCode(String exportRequestCode) {
        QItemExportEntity qItemExportEntity = QItemExportEntity.itemExportEntity;
        //        QWoMaterialExportEntity qWoMaterialExportEntity = QWoMaterialExportEntity.woMaterialExportEntity;
        JPAQuery<ItemExportDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QItemExportDTO(
                    qItemExportEntity.id,
                    qItemExportEntity.itemCode,
                    qItemExportEntity.exportRequestCode,
                    qItemExportEntity.itemName,
                    qItemExportEntity.description,
                    qItemExportEntity.itemGroupId,
                    qItemExportEntity.requestQuantity,
                    qItemExportEntity.unexportedQuantity,
                    qItemExportEntity.note,
                    qItemExportEntity.uom,
                    qItemExportEntity.createdAt,
                    qItemExportEntity.createdBy,
                    qItemExportEntity.updatedAt,
                    qItemExportEntity.updatedBy,
                    qItemExportEntity.stockId,
                    qItemExportEntity.materialId,
                    qItemExportEntity.warehouseCode,
                    qItemExportEntity.itemCode,
                    qItemExportEntity.issuedQuantity
                )
            )
            .from(qItemExportEntity);
        //            .join(qWoMaterialExportEntity).on(qItemExportEntity.materialId.eq(qWoMaterialExportEntity.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qItemExportEntity.isActive.eq(true)).and(qItemExportEntity.exportRequestCode.eq(exportRequestCode));
        query.where(booleanBuilder);
        return query.fetch();
    }

    @Override
    public List<ItemExportDTO> getAllItemOtherByExportRequestCode(String exportRequestCode) {
        QItemExportEntity qItemExportEntity = QItemExportEntity.itemExportEntity;
        JPAQuery<ItemExportDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QItemExportDTO(
                    qItemExportEntity.id,
                    qItemExportEntity.productCode,
                    qItemExportEntity.exportRequestCode,
                    qItemExportEntity.itemName,
                    qItemExportEntity.description,
                    qItemExportEntity.itemGroupId,
                    qItemExportEntity.requestQuantity,
                    qItemExportEntity.unexportedQuantity,
                    qItemExportEntity.note,
                    qItemExportEntity.uom,
                    qItemExportEntity.createdAt,
                    qItemExportEntity.createdBy,
                    qItemExportEntity.updatedAt,
                    qItemExportEntity.updatedBy,
                    qItemExportEntity.stockId,
                    qItemExportEntity.materialId,
                    qItemExportEntity.warehouseCode,
                    qItemExportEntity.itemCode,
                    qItemExportEntity.issuedQuantity
                )
            )
            .from(qItemExportEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qItemExportEntity.isActive.eq(true)).and(qItemExportEntity.exportRequestCode.eq(exportRequestCode));
        query.where(booleanBuilder);
        return query.fetch();
    }

    public List<ItemExportDTO> getAllItemByGdnCodeV2(String gdnCode) {
        QItemExportEntity qItemExportEntity = QItemExportEntity.itemExportEntity;
        JPAQuery<ItemExportDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QItemExportDTO(
                    qItemExportEntity.id,
                    qItemExportEntity.exportRequestCode,
                    qItemExportEntity.requestQuantity,
                    qItemExportEntity.actualQuantity,
                    qItemExportEntity.description,
                    qItemExportEntity.itemGroupId,
                    qItemExportEntity.itemName,
                    qItemExportEntity.itemName,
                    qItemExportEntity.note,
                    qItemExportEntity.productCode,
                    qItemExportEntity.uom,
                    qItemExportEntity.unexportedQuantity,
                    qItemExportEntity.warehouseCode,
                    qItemExportEntity.issuedQuantity,
                    qItemExportEntity.itemCode
                )
            )
            .from(qItemExportEntity)
            .where(qItemExportEntity.gdnCode.eq(gdnCode));

        return query.fetch();
    }

    /**
     * Get all items by GDN code from SAP
     * @return
     */

    public List<ItemExportEntity> getAllItemByGdnCodeQms(String exportRequestCode, String gdnCode) {
        QItemExportEntity qExportItemV2Entity = QItemExportEntity.itemExportEntity;
        QExportItemLocationPackageEntity qExportItemLocationPackageEntity =
            QExportItemLocationPackageEntity.exportItemLocationPackageEntity;
        JPAQuery<ItemExportEntity> query = new JPAQueryFactory(entityManager).selectFrom(qExportItemV2Entity);
        JPAQuery<ExportItemLocationPackageEntity> query1 = new JPAQueryFactory(entityManager)
            .selectFrom(qExportItemLocationPackageEntity)
            .where(
                qExportItemLocationPackageEntity.exportItemId
                    .eq(qExportItemV2Entity.id)
                    .and(qExportItemLocationPackageEntity.gdnCode.eq(gdnCode))
            );
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qExportItemV2Entity.exportRequestCode.equalsIgnoreCase(exportRequestCode))
            .and(query1.exists())
            .and(qExportItemV2Entity.isActive.eq(true));
        query.where(booleanBuilder);
        return query.fetch();
    }

    public Page<StockDTO> findStockExportHistoryByPhysicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable) {
        StockDTO filter = input.getFilter();
        QItemExportEntity qItemExportEntity = QItemExportEntity.itemExportEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QExportItemLocationPackageEntity qExportPackage = QExportItemLocationPackageEntity.exportItemLocationPackageEntity;
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemExportEntity.id,
                    qItemExportEntity.productCode,
                    qExportPackage.gdnCode,
                    qItemExportEntity.itemName,
                    qItemExportEntity.itemGroupId,
                    qItemExportEntity.description,
                    qItemExportEntity.uom,
                    qGdnEntity.exportAt,
                    qItemExportEntity.createdAt,
                    qLocationWarehouse.locationCode,
                    qLocationWarehouse.locationName,
                    qGdnEntity.exportType,
                    qPackageEntity.itemQuantity.multiply(qExportPackage.exportPackageQuantity).sum()
                )
            )
            .from(qItemExportEntity)
            .leftJoin(qExportPackage)
            .on(qExportPackage.exportItemId.eq(qItemExportEntity.id))
            .leftJoin(qLocationPackageEntity)
            .on(qExportPackage.locationPackageId.eq(qLocationPackageEntity.id))
            .leftJoin(qPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qGdnEntity)
            .on(qGdnEntity.gdnCode.eq(qExportPackage.gdnCode))
            .groupBy(qExportPackage.gdnCode, qItemExportEntity.productCode, qLocationWarehouse.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qItemExportEntity.isActive.eq(true))
            .and(qGdnEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qExportPackage.isActive.isTrue().or(qExportPackage.isActive.isNull()));

        if (!StringUtils.isEmpty(input.getCommon())) {
            String common = input.getCommon().trim();
            booleanBuilder.and(
                qItemExportEntity.productCode.containsIgnoreCase(common).or(qItemExportEntity.itemName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemExportEntity.productCode.containsIgnoreCase(filter.getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(filter.getItemName())) {
            booleanBuilder.and(qItemExportEntity.itemName.containsIgnoreCase(filter.getItemName().trim()));
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qItemExportEntity.description.containsIgnoreCase(filter.getDescription().trim()));
        }
        if (!StringUtils.isEmpty(filter.getUom())) {
            booleanBuilder.and(qItemExportEntity.uom.containsIgnoreCase(filter.getUom().trim()));
        }
        if (input.getFilter().getExportAt() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.goe(startOfDay(input.getFilter().getExportAt())));
        }
        if (input.getFilter().getExportAt2() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.loe(endOfDay(input.getFilter().getExportAt2())));
        }
        if (input.getFilter().getStartDate() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.goe(startOfDay(input.getFilter().getStartDate())));
        }
        if (input.getFilter().getEndDate() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.loe(endOfDay(input.getFilter().getEndDate())));
        }
        if (filter.getProductCodeList() != null) {
            booleanBuilder.and(qItemExportEntity.productCode.in(filter.getProductList()));
        }
        if (filter.getProductList() != null && !filter.getProductList().isEmpty()) {
            booleanBuilder.and(qItemExportEntity.productCode.in(filter.getProductList()));
        }
        if (filter.getLocationWarehouseList() != null && !filter.getLocationWarehouseList().isEmpty()) {
            booleanBuilder.and(qLocationWarehouse.locationCode.in(filter.getLocationWarehouseList()));
        }
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemExportEntity.productCode.eq(filter.getProductCode()));
        }
        if (!StringUtils.isEmpty(filter.getLocationWarehouseCode())) {
            booleanBuilder.and(qLocationWarehouse.locationCode.eq(filter.getLocationWarehouseCode()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (input.getSortProperty().equals("exportAt")) {
                fieldPath = Expressions.path(Object.class, qGdnEntity, input.getSortProperty());
            } else {
                fieldPath = Expressions.path(Object.class, qItemExportEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.from(qItemExportEntity).where(booleanBuilder);
        List<StockDTO> itemList = query.fetch();
        return new PageImpl<>(itemList, pageable, query.fetchCount());
    }

    public Page<StockDTO> findStockExportHistoryByLogicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable) {
        StockDTO filter = input.getFilter();
        QItemExportEntity qItemExportEntity = QItemExportEntity.itemExportEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QExportItemLocationPackageEntity qExportPackage = QExportItemLocationPackageEntity.exportItemLocationPackageEntity;
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemExportEntity.id,
                    qItemExportEntity.productCode,
                    qExportPackage.gdnCode,
                    qItemExportEntity.itemName,
                    qItemExportEntity.itemGroupId,
                    qItemExportEntity.description,
                    qItemExportEntity.uom,
                    qGdnEntity.exportAt,
                    qItemExportEntity.createdAt,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qGdnEntity.exportType,
                    qPackageEntity.itemQuantity.multiply(qExportPackage.exportPackageQuantity).sum()
                )
            )
            .from(qItemExportEntity)
            .leftJoin(qExportPackage)
            .on(qExportPackage.exportItemId.eq(qItemExportEntity.id))
            .leftJoin(qLocationPackageEntity)
            .on(qExportPackage.locationPackageId.eq(qLocationPackageEntity.id))
            .leftJoin(qPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qGdnEntity)
            .on(qGdnEntity.gdnCode.eq(qExportPackage.gdnCode))
            .leftJoin(qWarehouseEntity)
            .on(qWarehouseEntity.warehouseCode.eq(qGdnEntity.warehouseCode))
            .groupBy(qExportPackage.gdnCode, qItemExportEntity.productCode, qLocationWarehouse.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qItemExportEntity.isActive.eq(true))
            .and(qGdnEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qExportPackage.isActive.isTrue().or(qExportPackage.isActive.isNull()))
            .and(qWarehouseEntity.isActive.isTrue().and(qWarehouseEntity.status.eq(Constants.WAREHOUSE.STATUS.ACTIVE)));

        if (!StringUtils.isEmpty(input.getCommon())) {
            String common = input.getCommon().trim();
            booleanBuilder.and(
                qItemExportEntity.productCode.containsIgnoreCase(common).or(qItemExportEntity.itemName.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemExportEntity.productCode.eq(filter.getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(filter.getWarehouseCode())) {
            booleanBuilder.and(qWarehouseEntity.warehouseCode.eq(filter.getWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(filter.getItemName())) {
            booleanBuilder.and(qItemExportEntity.itemName.containsIgnoreCase(filter.getItemName().trim()));
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qItemExportEntity.description.containsIgnoreCase(filter.getDescription().trim()));
        }
        if (!StringUtils.isEmpty(filter.getUom())) {
            booleanBuilder.and(qItemExportEntity.uom.containsIgnoreCase(filter.getUom().trim()));
        }
        //        if (input.getFilter().getExportAt() != null) {
        //            booleanBuilder.and(
        //                qGdnEntity.exportAt.goe(startOfDay(input.getFilter().getExportAt()))
        //            );
        //        }
        //        if (input.getFilter().getExportAt2() != null) {
        //            booleanBuilder.and(
        //                qGdnEntity.exportAt.loe(endOfDay(input.getFilter().getExportAt2()))
        //            );
        //        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(qItemExportEntity.createdAt.goe(startOfDay(input.getFilter().getCreatedAt())));
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(qItemExportEntity.createdAt.loe(endOfDay(input.getFilter().getCreatedAt2())));
        }
        if (input.getFilter().getStartDate() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.goe(startOfDay(input.getFilter().getStartDate())));
        }
        if (input.getFilter().getEndDate() != null) {
            booleanBuilder.and(qGdnEntity.exportAt.loe(endOfDay(input.getFilter().getEndDate())));
        }
        if (filter.getProductCodeList() != null) {
            booleanBuilder.and(qItemExportEntity.productCode.in(filter.getProductList()));
        }
        if (filter.getWarehouseCodeList() != null) {
            booleanBuilder.and(qWarehouseEntity.warehouseCode.in(filter.getWarehouseCodeList()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (input.getSortProperty().equals("exportAt")) {
                fieldPath = Expressions.path(Object.class, qGdnEntity, input.getSortProperty());
            } else {
                fieldPath = Expressions.path(Object.class, qItemExportEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.from(qItemExportEntity).where(booleanBuilder);
        List<StockDTO> itemList = query.fetch();
        return new PageImpl<>(itemList, pageable, query.fetchCount());
    }
}
