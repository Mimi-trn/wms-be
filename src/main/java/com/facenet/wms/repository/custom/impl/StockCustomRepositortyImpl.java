package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.StockLocationRepository;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.StockReportFilter;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Utils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class StockCustomRepositortyImpl implements StockCustomRepositorty {

    @Autowired
    private StockLocationRepository stockLocationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<StockDTO> getStockByLogicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QStockEntity qStockEntity = QStockEntity.stockEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode.concat("_").concat(qWarehouseEntity.warehouseCode),
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qWarehouseEntity.warehouseId,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qItemEntity.itemGroupId,
                    qItemEntity.description,
                    qItemEntity.uom,
                    //                    qStockEntity.minQuantity,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum(),
                    qLocationPackageEntity.packageHoldQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum(),
                    (
                        qLocationPackageEntity.packageQuantity
                            .doubleValue()
                            .subtract(qLocationPackageEntity.packageHoldQuantity)
                            .doubleValue()
                    ).multiply(qPackageEntity.itemQuantity)
                        .sum()
                )
            )
            .from(qItemEntity)
            .leftJoin(qPackageEntity)
            .on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qGrnEntity)
            .on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
            //            .leftJoin(qStockEntity).on((qGrnEntity.warehouseCode.eq(qStockEntity.warehouseCode)).and(qStockEntity.productCode.eq(qItemEntity.productCode)))
            .join(qWarehouseEntity)
            .on(qWarehouseEntity.warehouseCode.eq(qGrnEntity.warehouseCode))
            .groupBy(qItemEntity.productCode, qWarehouseEntity.warehouseCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qItemEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue())
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qGrnEntity.isActive.isTrue())
            .and(qWarehouseEntity.isActive.isTrue())
            .and(qWarehouseEntity.status.eq(Constants.WAREHOUSE.STATUS.ACTIVE));
        if (!StringUtils.isEmpty(input.getCommon())) {
            String common = input.getCommon().trim();
            booleanBuilder.and(
                qItemEntity.productCode
                    .containsIgnoreCase(common)
                    .or(qItemEntity.itemName.containsIgnoreCase(common))
                    .or(qLocationWarehouse.locationCode.containsIgnoreCase(common))
                    .or(qLocationWarehouse.locationName.containsIgnoreCase(common))
                    .or(qItemEntity.uom.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        //        booleanBuilder.and(qStockEntity.isActive.eq(true));
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(input.getFilter().getItemName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qWarehouseEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseName())) {
            booleanBuilder.and(qWarehouseEntity.warehouseName.containsIgnoreCase(input.getFilter().getWarehouseName().trim()));
        }
        if (input.getFilter().getWarehouseId() != null) {
            booleanBuilder.and(qWarehouseEntity.warehouseId.eq(input.getFilter().getWarehouseId()));
        }
        if (input.getFilter().getItemGroup() != null) {
            booleanBuilder.and(qItemEntity.itemGroupId.eq(input.getFilter().getItemGroup()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(input.getFilter().getUom().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getDescription())) {
            booleanBuilder.and(qItemEntity.description.containsIgnoreCase(input.getFilter().getDescription().trim()));
        }
        //        if (input.getFilter().getMinQuantity() != null) {
        //            booleanBuilder.and(
        //                qStockEntity.minQuantity.eq(input.getFilter().getMinQuantity())
        //            );
        //        }
        if (input.getFilter().getRemainQuantity() != null) {
        }
        if (input.getFilter().getHoldQuantity() != null) {
        }
        if (input.getFilter().getAvailableQuantity() != null) {
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (
                input.getSortProperty().equals("warehouseName") ||
                    input.getSortProperty().equals("warehouseId") ||
                    input.getSortProperty().equals("warehouseCode")
            ) {
                fieldPath = Expressions.path(Object.class, qLocationWarehouse, input.getSortProperty());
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

    @Override
    public Page<StockAtDashboardDTO> getStockForDashboard(PageFilterInput<StockAtDashboardDTO> input, Pageable pageable) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        JPAQuery<StockAtDashboardDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockAtDashboardDTO(
                    qItemEntity.id,
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qItemEntity.description,
                    qItemEntity.uom,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity),
                    qPackageEntity.grnCode,
                    qItemEntity.expiredDate
                )
            )
            .from(qItemEntity)
            .leftJoin(qPackageEntity)
            .on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qGrnEntity)
            .on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        //        booleanBuilder.and(qStockEntity.isActive.eq(true));
        booleanBuilder.and(qItemEntity.isActive.isTrue());
        //        booleanBuilder.and(qPackageEntity.isActive.isTrue());
        //        booleanBuilder.and(qLocationEntity.isActive.isTrue());
        booleanBuilder.and(qItemEntity.expiredDate.before(Utils.endOfDay(Instant.now().plus(Duration.ofDays(14)))));
        booleanBuilder.and(qGrnEntity.status.notIn(0, 1));
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(input.getFilter().getItemName().trim()));
        }
        //        if (!StringUtils.isEmpty(input.getFilter().getLocationDesc())) {
        //            booleanBuilder.and(
        //                qStockEntity.warehouseCode.containsIgnoreCase(input.getFilter().getLocationDesc())
        //            );
        //        }
        //        if (!StringUtils.isEmpty(input.getFilter().getLocationCode())) {
        //            booleanBuilder.and(
        //                qWarehouseEntity.warehouseName.containsIgnoreCase(input.getFilter().getLocationCode())
        //            );
        //        }
        if (!StringUtils.isEmpty(input.getFilter().getGrnCode())) {
            booleanBuilder.and(qPackageEntity.grnCode.containsIgnoreCase(input.getFilter().getGrnCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(input.getFilter().getUom().trim()));
        }
        if (input.getFilter().getExpiredDate() != null) {
            booleanBuilder.and(qItemEntity.expiredDate.goe(Utils.startOfDay(input.getFilter().getExpiredDate())));
        }
        if (input.getFilter().getExpiredDate2() != null) {
            booleanBuilder.and(qItemEntity.expiredDate.loe(Utils.endOfDay(input.getFilter().getExpiredDate2())));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            //            if (
            //                input.getSortProperty().equals("warehouseName")
            //                || input.getSortProperty().equals("warehouseCode")
            //            ) {
            //                fieldPath = Expressions.path(Object.class, qWarehouseEntity, input.getSortProperty());
            //            } else if (
            //                input.getSortProperty().equals("grnCode")
            //                || input.getSortProperty().equals("expiredDate")
            //            ) {
            //                fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            //            }else {
            //                fieldPath = Expressions.path(Object.class, qStockEntity, input.getSortProperty());
            //            }
            fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<StockAtDashboardDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    public List<StockDTO> getStockListByLocationWarehouseAndProductCode(String productCode) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qLocationWarehouse.locationCode,
                    qLocationWarehouse.locationName,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qLocationPackageEntity)
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qPackageEntity)
            .on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .groupBy(qItemEntity.productCode, qLocationEntity.storeId);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationEntity.isActive.isTrue().or(qLocationEntity.isActive.isNull()))
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()))
            .and(qLocationWarehouse.isActive.isTrue().or(qLocationWarehouse.isActive.isNull()));
        if (StringUtils.isEmpty(productCode)) {
            booleanBuilder.and(qItemEntity.productCode.eq(productCode));
        }
        query.where(booleanBuilder);
        return query.fetch();
    }

    public Page<StockDTO> getStockListByProductCode(PageFilterInput<StockDTO> input, Pageable pageable) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qLocationPackageEntity)
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qPackageEntity)
            .on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .groupBy(qItemEntity.productCode);
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationEntity.isActive.isTrue().or(qLocationEntity.isActive.isNull()))
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()));
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (input.getFilter().getProductCodeList() != null && !input.getFilter().getProductCodeList().isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(input.getFilter().getProductCodeList()));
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
        List<StockDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    public Double getRemainQuantityByProductCode(String productCode, String warehouseCode) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qLocationPackageEntity)
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qPackageEntity)
            .on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .leftJoin(qGrnEntity)
            .on(qPackageEntity.grnCode.eq(qGrnEntity.grnCode))
            .groupBy(qItemEntity.productCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationEntity.isActive.isTrue().or(qLocationEntity.isActive.isNull()))
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()))
            .and(qItemEntity.productCode.eq(productCode));
        if (!StringUtils.isEmpty(warehouseCode)) {
            booleanBuilder.and(qGrnEntity.warehouseCode.eq(warehouseCode));
        }
        query.where(booleanBuilder);
        Double result;
        if (query.fetch().isEmpty()) {
            result = 0D;
        } else {
            result = query.fetch().get(0).getRemainQuantity() == null ? 0 : query.fetch().get(0).getRemainQuantity();
        }
        System.out.println(result);
        return result;
    }

    public Double getStockQuantityByProductCode(String itemCode, String warehouseCode) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QStockEntity qStockEntity = QStockEntity.stockEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(new QStockDTO(qStockEntity.itemCode, qStockEntity.stockQuantity))
            .from(qStockEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qStockEntity.itemCode.eq(itemCode)).and(qStockEntity.warehouseCode.eq(warehouseCode));

        query.where(booleanBuilder);
        Double result;
        if (query.fetch().isEmpty()) {
            result = 0D;
        } else {
            result = query.fetch().get(0).getRemainQuantity() == null ? 0 : query.fetch().get(0).getRemainQuantity();
        }
        System.out.println(result);
        return result;
    }

    public List<StockDTO> getStockReportMkv(StockReportFilter stockReportFilter) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QExportItemLocationPackageEntity qExportItemLocationPackageEntity =
            QExportItemLocationPackageEntity.exportItemLocationPackageEntity;
        QItemExportEntity qItemExport = QItemExportEntity.itemExportEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qItemEntity.description,
                    qLocationWarehouse.locationCode,
                    qLocationWarehouse.locationName,
                    qItemEntity.itemGroupId,
                    qItemEntity.uom,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum(),
                    (
                        qLocationPackageEntity.packageQuantity
                            .doubleValue()
                            .subtract(qLocationPackageEntity.packageHoldQuantity)
                            .doubleValue()
                    ).multiply(qPackageEntity.itemQuantity)
                        .sum(),
                    qLocationPackageEntity.importPackageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum(),
                    qExportItemLocationPackageEntity.exportPackageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qItemEntity)
            .leftJoin(qPackageEntity)
            .on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qExportItemLocationPackageEntity)
            .on(qLocationPackageEntity.id.eq(qExportItemLocationPackageEntity.locationPackageId))
            .leftJoin(qItemExport)
            .on(qItemExport.id.eq(qExportItemLocationPackageEntity.exportItemId))
            .leftJoin(qGrnEntity)
            .on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
            .leftJoin(qGdnEntity)
            .on(qExportItemLocationPackageEntity.gdnCode.equalsIgnoreCase(qGdnEntity.gdnCode))
            .groupBy(qItemEntity.productCode, qLocationWarehouse.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qItemEntity.consignmentContractCode.isNull())
            .and(qItemEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.eq(true).or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue())
            .and(qExportItemLocationPackageEntity.isActive.isTrue().or(qExportItemLocationPackageEntity.isActive.isNull()))
            .and(qItemExport.isActive.isTrue().or(qItemExport.isActive.isNull()))
            .and(qLocationWarehouse.isActive.isTrue());
        if (!stockReportFilter.getProductList().isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(stockReportFilter.getProductList()));
        }
        if (!stockReportFilter.getLocationWarehouseList().isEmpty()) {
            booleanBuilder.and(qLocationWarehouse.locationCode.in(stockReportFilter.getLocationWarehouseList()));
        }
        if (stockReportFilter.getStartDate() != null) {
            booleanBuilder
                .and(qGrnEntity.importAt.goe(Utils.startOfDay(stockReportFilter.getStartDate())))
                .and(qGdnEntity.exportAt.goe(Utils.startOfDay(stockReportFilter.getStartDate())));
        }
        if (stockReportFilter.getEndDate() != null) {
            booleanBuilder
                .and(qGrnEntity.importAt.loe(Utils.endOfDay(stockReportFilter.getEndDate())))
                .and(qGdnEntity.exportAt.loe(Utils.endOfDay(stockReportFilter.getEndDate())));
        }
        query.from(qItemEntity).where(booleanBuilder);
        List<StockDTO> itemList = query.fetch();
        return itemList;
    }

    public List<StockDTO> getRemainList() {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qItemEntity.description,
                    qItemEntity.uom,
                    (
                        qLocationPackageEntity.packageQuantity
                            .doubleValue()
                            .subtract(qLocationPackageEntity.packageHoldQuantity)
                            .doubleValue()
                    ).multiply(qPackageEntity.itemQuantity)
                        .sum()
                )
            )
            .from(qLocationPackageEntity)
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qPackageEntity)
            .on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .leftJoin(qGrnEntity)
            .on(qPackageEntity.grnCode.eq(qGrnEntity.grnCode))
            .groupBy(qItemEntity.productCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qLocationEntity.isActive.isTrue().or(qLocationEntity.isActive.isNull()))
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()))
            .and(qItemEntity.consignmentContractCode.isNull())
            .and(qGrnEntity.warehouseCode.notIn(Constants.WAREHOUSE.NGHN))
            .and(qLocationPackageEntity.packageQuantity.gt(0));
        query.where(booleanBuilder);
        List<StockDTO> result = query.fetch();
        return result;
    }

    public Page<StockDTO> getAllStockByPhysicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        //        QStockEntity qStockEntity = QStockEntity.stockEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemEntity.productCode.concat("_").concat(qLocationWarehouse.locationCode),
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qLocationWarehouse.id,
                    qLocationWarehouse.locationCode,
                    qLocationWarehouse.locationName,
                    qItemEntity.itemGroupId,
                    qItemEntity.description,
                    qItemEntity.uom,
                    //                    qStockEntity.minQuantity,
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum(),
                    qLocationPackageEntity.packageHoldQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum(),
                    (
                        qLocationPackageEntity.packageQuantity
                            .doubleValue()
                            .subtract(qLocationPackageEntity.packageHoldQuantity)
                            .doubleValue()
                    ).multiply(qPackageEntity.itemQuantity)
                        .sum()
                )
            )
            .from(qItemEntity)
            .leftJoin(qPackageEntity)
            .on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qGrnEntity)
            .on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
            .leftJoin(qWarehouseEntity)
            .on(qWarehouseEntity.warehouseCode.eq(qGrnEntity.warehouseCode))
            //            .leftJoin(qStockEntity).on((qGrnEntity.warehouseCode.eq(qStockEntity.warehouseCode)).and(qStockEntity.productCode.eq(qItemEntity.productCode)))
            .groupBy(qItemEntity.productCode, qLocationWarehouse.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qItemEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue())
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qGrnEntity.isActive.isTrue())
            .and(qWarehouseEntity.isActive.isTrue())
            .and(qWarehouseEntity.status.eq(Constants.WAREHOUSE.STATUS.ACTIVE));
        if (!StringUtils.isEmpty(input.getCommon())) {
            String common = input.getCommon().trim();
            booleanBuilder.and(
                qItemEntity.productCode
                    .containsIgnoreCase(common)
                    .or(qItemEntity.itemName.containsIgnoreCase(common))
                    .or(qLocationWarehouse.locationCode.containsIgnoreCase(common))
                    .or(qLocationWarehouse.locationName.containsIgnoreCase(common))
                    .or(qItemEntity.uom.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(input.getFilter().getItemName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qLocationWarehouse.locationCode.containsIgnoreCase(input.getFilter().getWarehouseCode().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseName())) {
            booleanBuilder.and(qLocationWarehouse.locationName.containsIgnoreCase(input.getFilter().getWarehouseName().trim()));
        }
        if (input.getFilter().getWarehouseId() != null) {
            booleanBuilder.and(qLocationWarehouse.id.eq(input.getFilter().getWarehouseId()));
        }
        if (input.getFilter().getItemGroup() != null) {
            booleanBuilder.and(qItemEntity.itemGroupId.eq(input.getFilter().getItemGroup()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(input.getFilter().getUom().trim()));
        }
        //        if (input.getFilter().getMinQuantity() != null) {
        //            booleanBuilder.and(
        //                qStockEntity.minQuantity.eq(input.getFilter().getMinQuantity())
        //            );
        //        }
        if (input.getFilter().getRemainQuantity() != null) {
        }
        if (input.getFilter().getHoldQuantity() != null) {
        }
        if (input.getFilter().getAvailableQuantity() != null) {
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (
                input.getSortProperty().equals("warehouseName") ||
                    input.getSortProperty().equals("warehouseId") ||
                    input.getSortProperty().equals("warehouseCode")
            ) {
                fieldPath = Expressions.path(Object.class, qLocationWarehouse, input.getSortProperty());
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

    public Map<String, Double> getImportMapForReport(
        Instant startDate,
        Instant endDate,
        List<String> productList,
        List<String> locationWarehouseList
    ) {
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
                    qItemEntity.productCode.concat("_").concat(qLocationWarehouse.locationCode),
                    //Tổng nhập
                    qLocationPackageEntity.importPackageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qItemEntity)
            .leftJoin(qPackageEntity)
            .on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qGrnEntity)
            .on(
                qPackageEntity.grnCode
                    .equalsIgnoreCase(qGrnEntity.grnCode)
                    .and(qGrnEntity.importAt.goe(startDate))
                    .and(qGrnEntity.importAt.loe(endDate))
            )
            .join(qWarehouseEntity)
            .on(qGrnEntity.warehouseCode.eq(qWarehouseEntity.warehouseCode))
            .groupBy(qItemEntity.productCode, qLocationWarehouse.locationCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            //            .and(qItemEntity.consignmentContractCode.isNull())
            .and(qItemEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.eq(true).or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue())
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qWarehouseEntity.isActive.isTrue().and(qWarehouseEntity.status.eq(Constants.WAREHOUSE.STATUS.ACTIVE)));

        if (productList != null && !productList.isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(productList));
        }
        if (locationWarehouseList != null && !locationWarehouseList.isEmpty()) {
            booleanBuilder.and(qLocationWarehouse.locationCode.in(locationWarehouseList));
        }
        query.from(qItemEntity).where(booleanBuilder);
        List<StockDTO> result = query.fetch();
        return result.stream().collect(Collectors.toMap(StockDTO::getProductCode, StockDTO::getRemainQuantity));
    }

    public Map<String, Double> getExportMapForReport(
        Instant startDate,
        Instant endDate,
        List<String> productList,
        List<String> locationWarehouseList
    ) {
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QExportItemLocationPackageEntity qExportItemLocationPackageEntity =
            QExportItemLocationPackageEntity.exportItemLocationPackageEntity;
        QItemExportEntity qItemExport = QItemExportEntity.itemExportEntity;
        QGdnEntity qGdnEntity = QGdnEntity.gdnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qItemExport.productCode.concat("_").concat(qLocationWarehouse.locationCode),
                    //Tổng xuất
                    qExportItemLocationPackageEntity.exportPackageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qItemExport)
            .leftJoin(qExportItemLocationPackageEntity)
            .on(qItemExport.id.eq(qExportItemLocationPackageEntity.exportItemId))
            .leftJoin(qLocationPackageEntity)
            .on(qExportItemLocationPackageEntity.locationPackageId.eq(qLocationPackageEntity.id))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qPackageEntity)
            .on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qGdnEntity)
            .on(
                qExportItemLocationPackageEntity.gdnCode
                    .equalsIgnoreCase(qGdnEntity.gdnCode)
                    .and(qGdnEntity.exportAt.goe(startDate))
                    .and(qGdnEntity.exportAt.loe(endDate))
            )
            .join(qWarehouseEntity)
            .on(qGdnEntity.warehouseCode.eq(qWarehouseEntity.warehouseCode))
            .groupBy(qItemExport.productCode, qLocationWarehouse.locationCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            //            .and(qItemEntity.consignmentContractCode.isNull())
            .and(qPackageEntity.isActive.eq(true).or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue())
            .and(qExportItemLocationPackageEntity.isActive.isTrue())
            .and(qItemExport.isActive.isTrue().or(qItemExport.isActive.isNull()))
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qWarehouseEntity.isActive.isTrue().and(qWarehouseEntity.status.eq(Constants.WAREHOUSE.STATUS.ACTIVE)));

        if (productList != null && !productList.isEmpty()) {
            booleanBuilder.and(qItemExport.productCode.in(productList));
        }
        if (locationWarehouseList != null && !locationWarehouseList.isEmpty()) {
            booleanBuilder.and(qLocationWarehouse.locationCode.in(locationWarehouseList));
        }
        query.where(booleanBuilder);
        List<StockDTO> result = query.fetch();
        return result.stream().collect(Collectors.toMap(StockDTO::getProductCode, StockDTO::getRemainQuantity));
    }

    public Map<String, Double> getAllStockByPhysicalWarehouseForReport(List<String> productCodeList, List<String> locationWarehouseList) {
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
                    qItemEntity.productCode.concat("_").concat(qLocationWarehouse.locationCode),
                    qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum()
                    //                    (qLocationPackageEntity.packageQuantity.doubleValue().subtract(qLocationPackageEntity.packageHoldQuantity).doubleValue()).multiply(qPackageEntity.itemQuantity).sum()
                )
            )
            .from(qItemEntity)
            .leftJoin(qPackageEntity)
            .on(qItemEntity.id.eq(qPackageEntity.itemId))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .leftJoin(qLocationEntity)
            .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .join(qLocationWarehouse)
            .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
            .leftJoin(qGrnEntity)
            .on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
            .groupBy(qItemEntity.productCode, qLocationEntity.storeId);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qItemEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue())
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qGrnEntity.isActive.isTrue());
        if (productCodeList != null && !productCodeList.isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(productCodeList));
        }
        if (locationWarehouseList != null && !locationWarehouseList.isEmpty()) {
            booleanBuilder.and(qLocationWarehouse.locationCode.in(locationWarehouseList));
        }
        query.where(booleanBuilder);
        List<StockDTO> result = query.fetch();
        return result.stream().collect(Collectors.toMap(StockDTO::getProductCode, StockDTO::getRemainQuantity));
    }

    public List<StockDTO> getStockHistoryForReport(
        Instant startDate,
        Instant endDate,
        List<String> productCodeList,
        List<String> locationWarehouseList
    ) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationEntity qLocationWarehouse = new QLocationEntity("locationWarehouse");
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        QStockHistoryEntity qStockHistoryEntity = QStockHistoryEntity.stockHistoryEntity;

        JPAQuery<StockDTO> query;
        if (startDate.equals(Instant.now()) || startDate.isAfter(Instant.now())) {
            //Lay map so luong ton hien tai
            query =
                new JPAQueryFactory(entityManager)
                    .select(
                        new QStockDTO(
                            qItemEntity.productCode,
                            qItemEntity.itemName,
                            qLocationPackageEntity.packageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity).sum(),
                            qLocationWarehouse.locationCode,
                            qLocationWarehouse.locationName
                        )
                    )
                    .from(qItemEntity)
                    .leftJoin(qPackageEntity)
                    .on(qItemEntity.id.eq(qPackageEntity.itemId))
                    .leftJoin(qLocationPackageEntity)
                    .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
                    .leftJoin(qLocationEntity)
                    .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
                    .leftJoin(qLocationWarehouse)
                    .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
                    .leftJoin(qGrnEntity)
                    .on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
                    .leftJoin(qWarehouseEntity)
                    .on(qGrnEntity.warehouseCode.eq(qWarehouseEntity.warehouseCode))
                    .groupBy(qItemEntity.productCode, qLocationWarehouse.locationCode);
        } else {
            //Lấy map lịch sử tồn kho theo ngày
            query =
                new JPAQueryFactory(entityManager)
                    .select(
                        new QStockDTO(
                            qItemEntity.productCode,
                            qItemEntity.itemName,
                            qStockHistoryEntity.remainQuantity,
                            qLocationWarehouse.locationCode,
                            qLocationWarehouse.locationName
                        )
                    )
                    .from(qItemEntity)
                    .leftJoin(qPackageEntity)
                    .on(qItemEntity.id.eq(qPackageEntity.itemId))
                    .leftJoin(qLocationPackageEntity)
                    .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
                    .leftJoin(qLocationEntity)
                    .on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
                    .leftJoin(qLocationWarehouse)
                    .on(qLocationEntity.storeId.eq(qLocationWarehouse.id))
                    .leftJoin(qGrnEntity)
                    .on(qPackageEntity.grnCode.equalsIgnoreCase(qGrnEntity.grnCode))
                    .leftJoin(qWarehouseEntity)
                    .on(qGrnEntity.warehouseCode.eq(qWarehouseEntity.warehouseCode))
                    .leftJoin(qStockHistoryEntity)
                    .on(
                        qItemEntity.productCode
                            .eq(qStockHistoryEntity.productCode)
                            .and(qLocationWarehouse.locationCode.eq(qStockHistoryEntity.warehouseCode))
                            .and(qStockHistoryEntity.stockDate.eq(startDate))
                    )
                    .groupBy(qItemEntity.productCode, qLocationWarehouse.locationCode);
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            //            .and(qItemEntity.consignmentContractCode.isNull())
            .and(qItemEntity.isActive.isTrue())
            .and(qPackageEntity.isActive.eq(true).or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue())
            .and(qLocationWarehouse.isActive.isTrue())
            .and(qWarehouseEntity.isActive.isTrue().and(qWarehouseEntity.status.eq(Constants.WAREHOUSE.STATUS.ACTIVE)));
        if (productCodeList != null && !productCodeList.isEmpty()) {
            booleanBuilder.and(qItemEntity.productCode.in(productCodeList));
        }
        if (locationWarehouseList != null && !locationWarehouseList.isEmpty()) {
            booleanBuilder.and(qLocationWarehouse.locationCode.in(locationWarehouseList));
        }
        query.from(qItemEntity).where(booleanBuilder);
        List<StockDTO> itemList = query.fetch();
        return itemList;
    }

    public Map<String, Double> getStockHistoryLastPeriodForReport(
        Instant endDate,
        List<String> productCodeList,
        List<String> locationWarehouseList
    ) {
        QStockHistoryEntity qStockHistoryEntity = QStockHistoryEntity.stockHistoryEntity;
        JPAQuery<StockDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockDTO(
                    qStockHistoryEntity.productCode.concat("_").concat(qStockHistoryEntity.warehouseCode),
                    qStockHistoryEntity.remainQuantity
                )
            )
            .from(qStockHistoryEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qStockHistoryEntity.stockDate.eq(endDate));
        if (productCodeList != null && !productCodeList.isEmpty()) {
            booleanBuilder.and(qStockHistoryEntity.productCode.in(productCodeList));
        }
        if (locationWarehouseList != null && !locationWarehouseList.isEmpty()) {
            booleanBuilder.and(qStockHistoryEntity.warehouseCode.in(locationWarehouseList));
        }
        query.where(booleanBuilder);
        List<StockDTO> result = query.fetch();
        return result.stream().collect(Collectors.toMap(StockDTO::getProductCode, StockDTO::getRemainQuantity));
    }

    @Override
    public Page<StockLocationDTO> getAllV2(PageFilterInput<StockLocationDTO> input, Pageable pageable) {

        QStockLocationEntity qStockLocationEntity = QStockLocationEntity.stockLocationEntity;

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qStockLocationEntity.isActive.eq(true));

        // 🔍 Filter chung (common search)
        if (StringUtils.isNotEmpty(input.getCommon())) {
            String common = input.getCommon();
            booleanBuilder.andAnyOf(
                qStockLocationEntity.itemCode.equalsIgnoreCase(common),
                qStockLocationEntity.itemName.equalsIgnoreCase(common),
                qStockLocationEntity.warehouseCode.equalsIgnoreCase(common),
                qStockLocationEntity.warehouseName.equalsIgnoreCase(common)
            );
        }

        // 🎯 Các filter chi tiết
        if (StringUtils.isNotEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qStockLocationEntity.itemCode.eq(input.getFilter().getProductCode()));
        }

        if (StringUtils.isNotEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qStockLocationEntity.itemName.eq(input.getFilter().getItemName()));
        }

        if (StringUtils.isNotEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qStockLocationEntity.warehouseCode.eq(input.getFilter().getWarehouseCode()));
        }

        if (StringUtils.isNotEmpty(input.getFilter().getWarehouseName())) {
            booleanBuilder.and(qStockLocationEntity.warehouseName.eq(input.getFilter().getWarehouseName()));
        }
        if (StringUtils.isNotEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qStockLocationEntity.uom.containsIgnoreCase(input.getFilter().getUom()));
        }
        if (StringUtils.isNotEmpty(input.getFilter().getItemGroup())) {
            booleanBuilder.and(qStockLocationEntity.itemGroup.containsIgnoreCase(input.getFilter().getItemGroup()));
        }

        // 🧭 Lấy tất cả bản ghi thỏa điều kiện
        List<StockLocationEntity> entities = new JPAQueryFactory(entityManager)
            .selectFrom(qStockLocationEntity)
            .where(booleanBuilder)
            .fetch();

        // 🧮 Group theo warehouseCode + itemCode và cộng dồn quantity
        Map<String, StockLocationDTO> grouped = entities.stream()
            .collect(Collectors.toMap(
                e -> e.getWarehouseCode() + "-" + e.getItemCode(),
                e -> new StockLocationDTO(
                    e.getId(),
                    e.getWarehouseCode(),
                    e.getWarehouseName(),
                    e.getItemCode(),
                    e.getItemName(),
                    e.getItemGroup(),
                    e.getStockLocationQuantity(),
                    e.getUom(),
                    e.getItemCode(),
                    e.getStockLocationQuantity(),
                    e.getDescription()
                ),
                (dto1, dto2) -> {
                    dto1.setTotalStockQuantity(dto1.getTotalStockQuantity() + dto2.getTotalStockQuantity());
                    return dto1;
                }
            ));

        // 🧾 Chuyển sang list
        List<StockLocationDTO> resultList = new ArrayList<>(grouped.values());

        resultList.sort(Comparator.comparing(StockLocationDTO::getTotalStockQuantity).reversed());

        // 📄 Phân trang thủ công – phiên bản không lỗi
        int start = (int) pageable.getOffset();
        int total = resultList.size();

        // Nếu bắt đầu lớn hơn tổng số phần tử → trả list rỗng
        if (start >= total) {
            return new PageImpl<>(Collections.emptyList(), pageable, total);
        }

        int end = Math.min(start + pageable.getPageSize(), total);

        List<StockLocationDTO> pagedResult = resultList.subList(start, end);

        return new PageImpl<>(pagedResult, pageable, total);

    }

    public Page<StockLocationDTO> getAllByWarehouseCode(PageFilterInput<StockLocationDTO> input, Pageable pageable) {
        QStockLocationEntity qStockLocationEntity = QStockLocationEntity.stockLocationEntity;

        JPAQuery<StockLocationDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockLocationDTO(
                    qStockLocationEntity.id,
                    qStockLocationEntity.warehouseCode,
                    qStockLocationEntity.warehouseName,
                    qStockLocationEntity.itemCode,
                    qStockLocationEntity.itemName,
                    qStockLocationEntity.itemGroup,
                    qStockLocationEntity.stockLocationQuantity.sum(),
                    qStockLocationEntity.uom,
                    qStockLocationEntity.itemCode,
                    qStockLocationEntity.stockLocationQuantity.sum(),
                    qStockLocationEntity.description
                )
            )
            .from(qStockLocationEntity)
            .groupBy(qStockLocationEntity.warehouseCode, qStockLocationEntity.itemCode);

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qStockLocationEntity.isActive.eq(true));
        booleanBuilder.and(qStockLocationEntity.stockLocationQuantity.gt(0));
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qStockLocationEntity.warehouseCode.eq(input.getFilter().getWarehouseCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemCode())) {
            booleanBuilder.and(qStockLocationEntity.itemCode.eq(input.getFilter().getItemCode()));
        }

        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qStockLocationEntity, input.getSortProperty());

            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }

        query.where(booleanBuilder);

        return new PageImpl<>(query.fetch(), pageable, query.fetchCount());
    }
}
