package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.ExportItemLocationPackageCustomRepository;
import com.facenet.wms.service.dto.ExportItemLocationPackageDTO;
import com.facenet.wms.service.dto.QExportItemLocationPackageDTO;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import liquibase.util.StringUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.*;
import java.util.List;

public class ExportItemLocationPackageCustomRepositoryImpl implements ExportItemLocationPackageCustomRepository {
    @PersistenceContext
    private EntityManager entityManager;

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
    public List<ExportItemLocationPackageDTO> getExportItemLocationPackageForGdn(Integer exportItemId, String gdnCode) {
        QExportItemLocationPackageEntity qExportItemLocationPackageEntity = QExportItemLocationPackageEntity.exportItemLocationPackageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationEntity qLocationEntity1 = new QLocationEntity("locationWarehouse");
        QItemExportEntity qExportItemV2Entity = QItemExportEntity.itemExportEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<ExportItemLocationPackageDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QExportItemLocationPackageDTO(
                    qExportItemLocationPackageEntity.id,
                    qExportItemLocationPackageEntity.exportItemId,
                    qLocationPackageEntity.id,
                    qExportItemLocationPackageEntity.gdnCode,
                    qPackageEntity.grnCode,
                    qExportItemV2Entity.productCode,
                    qExportItemV2Entity.itemName,
                    qExportItemV2Entity.itemName,
                    qExportItemV2Entity.description,
                    qLocationEntity1.locationName,
                    qLocationEntity.locationCode,
                    qLocationEntity.locationName,
                    qPackageEntity.itemQuantity,
                    qLocationPackageEntity.packageQuantity,
                    qExportItemLocationPackageEntity.exportPackageQuantity,
                    qExportItemLocationPackageEntity.exportPackageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity),
                    qExportItemLocationPackageEntity.createdAt,
                    qExportItemLocationPackageEntity.createdBy,
                    qExportItemLocationPackageEntity.updatedAt,
                    qExportItemLocationPackageEntity.updatedBy
                ))
            .from(qExportItemLocationPackageEntity)
            .leftJoin(qLocationPackageEntity).on(qExportItemLocationPackageEntity.locationPackageId.eq(qLocationPackageEntity.id))
            .leftJoin(qExportItemV2Entity).on(qExportItemLocationPackageEntity.exportItemId.eq(qExportItemV2Entity.id))
            .leftJoin(qLocationEntity).on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationEntity1).on(qLocationEntity.storeId.eq(qLocationEntity1.id))
            .leftJoin(qPackageEntity).on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qItemEntity).on(qPackageEntity.itemId.eq(qItemEntity.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qExportItemLocationPackageEntity.gdnCode.eq(gdnCode))
            .and(qExportItemLocationPackageEntity.exportItemId.eq(exportItemId))
            .and(qExportItemLocationPackageEntity.isActive.isTrue())
            .and(qExportItemV2Entity.isActive.isTrue().or(qExportItemV2Entity.isNull()))
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue().or(qLocationEntity.isActive.isNull()))
            .and(qLocationEntity1.isActive.isTrue().or(qLocationEntity1.isActive.isNull()));
        query.where(booleanBuilder);
        List<ExportItemLocationPackageDTO> result = query.fetch();
        return result;
    }
    @Override
    public Page<ExportItemLocationPackageDTO> getExportItemLocationPackageForPickup(Integer exportItemId, String gdnCode, String locationCode, Pageable pageable) {
        QExportItemLocationPackageEntity qExportItemLocationPackageEntity = QExportItemLocationPackageEntity.exportItemLocationPackageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationEntity qLocationEntity1 = new QLocationEntity("locationWarehouse");
        QItemExportEntity qExportItemV2Entity = QItemExportEntity.itemExportEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<ExportItemLocationPackageDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QExportItemLocationPackageDTO(
                    qExportItemLocationPackageEntity.id,
                    qExportItemLocationPackageEntity.exportItemId,
                    qLocationPackageEntity.id,
                    qPackageEntity.id,
                    qExportItemLocationPackageEntity.gdnCode,
                    qPackageEntity.grnCode,
                    qExportItemV2Entity.productCode,
                    qExportItemV2Entity.itemName,
                    qExportItemV2Entity.itemName,
                    qExportItemV2Entity.description,
                    qExportItemV2Entity.uom,
                    qLocationEntity1.locationName,
                    qLocationEntity.locationCode,
                    qLocationEntity.locationName,
                    qPackageEntity.itemQuantity,
                    qLocationPackageEntity.packageQuantity,
                    qExportItemLocationPackageEntity.exportPackageQuantity,
                    qExportItemLocationPackageEntity.pickupQuantity,
                    qExportItemLocationPackageEntity.exportPackageQuantity.doubleValue().multiply(qPackageEntity.itemQuantity),
                    qExportItemLocationPackageEntity.createdAt,
                    qExportItemLocationPackageEntity.createdBy,
                    qExportItemLocationPackageEntity.updatedAt,
                    qExportItemLocationPackageEntity.updatedBy
                ))
            .from(qExportItemLocationPackageEntity)
            .leftJoin(qLocationPackageEntity).on(qExportItemLocationPackageEntity.locationPackageId.eq(qLocationPackageEntity.id))
            .leftJoin(qExportItemV2Entity).on(qExportItemLocationPackageEntity.exportItemId.eq(qExportItemV2Entity.id))
            .leftJoin(qLocationEntity).on(qLocationPackageEntity.locationId.eq(qLocationEntity.id))
            .leftJoin(qLocationEntity1).on(qLocationEntity.storeId.eq(qLocationEntity1.id))
            .leftJoin(qPackageEntity).on(qLocationPackageEntity.packageId.eq(qPackageEntity.id))
            .leftJoin(qItemEntity).on(qPackageEntity.itemId.eq(qItemEntity.id));
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qExportItemLocationPackageEntity.gdnCode.eq(gdnCode))
//            .and(qExportItemLocationPackageEntity.exportItemId.eq(exportItemId))
            .and(qExportItemLocationPackageEntity.isActive.isTrue())
            .and(qExportItemV2Entity.isActive.isTrue().or(qExportItemV2Entity.isNull()))
            .and(qPackageEntity.isActive.isTrue().or(qPackageEntity.isActive.isNull()))
            .and(qLocationEntity.isActive.isTrue().or(qLocationEntity.isActive.isNull()))
            .and(qLocationEntity1.isActive.isTrue().or(qLocationEntity1.isActive.isNull()));
        if (exportItemId != null) {
            booleanBuilder.and(qExportItemLocationPackageEntity.exportItemId.eq(exportItemId));
        }
        if (locationCode != null && !StringUtil.isEmpty(locationCode)) {
            booleanBuilder.and(qLocationEntity.locationCode.eq(locationCode));
        }
        query.where(booleanBuilder);
        List<ExportItemLocationPackageDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
