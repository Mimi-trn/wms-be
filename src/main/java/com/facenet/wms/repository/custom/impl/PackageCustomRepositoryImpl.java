package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.PackageCustomRepository;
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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class PackageCustomRepositoryImpl implements PackageCustomRepository {

    private final EntityManager entityManager;

    public PackageCustomRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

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
    public Page<PackageDTO> getAll(PageFilterInput<PackageDTO> input, Pageable pageable) {
        PackageDTO filter = input.getFilter();
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        JPAQuery<PackageDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QPackageDTO(
                    qPackageEntity.id,
                    qPackageEntity.itemId,
                    qItemEntity.productCode,
                    qPackageEntity.grnCode,
                    qItemEntity.itemName,
                    qItemEntity.description,
                    qItemEntity.uom,
                    qPackageEntity.itemQuantity,
                    qPackageEntity.packageQuantity,
                    qPackageEntity.status
                )
            )
            .from(qPackageEntity)
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qPackageEntity.isActive.eq(true)).and(qItemEntity.isActive.eq(true).or(qItemEntity.isActive.isNull()));
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (filter.getId() != null) {
            booleanBuilder.and(qPackageEntity.id.eq(filter.getId()));
        }
        if (filter.getItemId() != null) {
            booleanBuilder.and(qPackageEntity.itemId.eq(filter.getItemId()));
        }
        if (!StringUtils.isEmpty(filter.getProductCode())) {
            booleanBuilder.and(qItemEntity.productCode.containsIgnoreCase(filter.getProductCode().trim()));
        }
        if (!StringUtils.isEmpty(filter.getGrnCode())) {
            booleanBuilder.and(qPackageEntity.grnCode.containsIgnoreCase(filter.getGrnCode().trim()));
        }
        if (!StringUtils.isEmpty(filter.getItemName())) {
            booleanBuilder.and(qItemEntity.itemName.containsIgnoreCase(filter.getItemName().trim()));
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qItemEntity.description.containsIgnoreCase(filter.getDescription().trim()));
        }
        if (!StringUtils.isEmpty(filter.getUom())) {
            booleanBuilder.and(qItemEntity.uom.containsIgnoreCase(filter.getUom().trim()));
        }
        if (filter.getItemQuantity() != null) {
            booleanBuilder.and(qPackageEntity.itemQuantity.eq(filter.getItemQuantity()));
        }
        if (filter.getPackageQuantity() != null) {
            booleanBuilder.and(qPackageEntity.packageQuantity.eq(filter.getPackageQuantity()));
        }
        if (filter.getStatus() != null) {
            booleanBuilder.and(qPackageEntity.status.eq(filter.getStatus()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (
                input.getSortProperty().equals("itemName") ||
                input.getSortProperty().equals("description") ||
                input.getSortProperty().equals("uom") ||
                input.getSortProperty().equals("productCode") ||
                input.getSortProperty().equals("grnCode")
            ) {
                fieldPath = Expressions.path(Object.class, qItemEntity, input.getSortProperty());
            } else {
                fieldPath = Expressions.path(Object.class, qPackageEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.from(qPackageEntity).where(booleanBuilder);
        List<PackageDTO> itemList = query.fetch();
        return new PageImpl<>(itemList, pageable, query.fetchCount());
    }

    @Override
    public List<PackageDTO> getListByGrnCodeAndItemId(String grnCode, Integer itemId) {
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        JPAQuery<PackageDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QPackageDTO(
                    qPackageEntity.id,
                    qPackageEntity.itemQuantity,
                    qPackageEntity.importPackageQuantity,
                    qPackageEntity.status,
                    qPackageEntity.itemQuantity.multiply(qPackageEntity.importPackageQuantity.doubleValue()),
                    qPackageEntity.warehouseCode,
                    qPackageEntity.locationCode,
                    qPackageEntity.locationName
                )
            )
            .from(qPackageEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qPackageEntity.isActive.eq(true))
            .and(qPackageEntity.grnCode.equalsIgnoreCase(grnCode))
            .and(qPackageEntity.itemId.eq(itemId));
        query.from(qPackageEntity).where(booleanBuilder);
        return query.fetch();
    }

    @Override
    public List<PackageDTO> getListByGrnCodeMobileV1(String grnCode) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        JPAQuery<PackageDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QPackageDTO(
                    qPackageEntity.id,
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qPackageEntity.itemQuantity,
                    qLocationPackageEntity.putawayQuantity.sum(),
                    qPackageEntity.importPackageQuantity
                )
            )
            .from(qPackageEntity)
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .groupBy(qPackageEntity.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qPackageEntity.isActive.eq(true))
            .and(qPackageEntity.grnCode.equalsIgnoreCase(grnCode))
            .and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()));
        query.from(qPackageEntity).where(booleanBuilder);
        return query.fetch();
    }

    public PackageDTO getPackageByIdForStorageRequest(Integer id) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QLocationPackageEntity qLocationPackageEntity = QLocationPackageEntity.locationPackageEntity;
        JPAQuery<PackageDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QPackageDTO(
                    qPackageEntity.id,
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qPackageEntity.itemQuantity,
                    qLocationPackageEntity.packageQuantity.sum(),
                    qPackageEntity.importPackageQuantity
                )
            )
            .from(qPackageEntity)
            .leftJoin(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .leftJoin(qLocationPackageEntity)
            .on(qPackageEntity.id.eq(qLocationPackageEntity.packageId))
            .groupBy(qPackageEntity.id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qPackageEntity.isActive.eq(true))
            .and(qPackageEntity.id.eq(id))
            .and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()));
        query.from(qPackageEntity).where(booleanBuilder);
        return query.fetch().get(0);
    }

    public List<QmsMksItemsDTO> getTotalProductImportQuantityByWoCodeQms(String woCode) {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;

        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qPackageEntity.isActive.isTrue());
        builder.and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()));
        builder.and(qGrnEntity.isActive.isTrue());
        builder.and(qGrnEntity.woCode.equalsIgnoreCase(woCode));
        builder.and(
            qGrnEntity.importType.eq(Constants.IMPORT_TYPE_PRODUCT)
                .or(
                    qGrnEntity.importType.eq(Constants.IMPORT_TYPE_OTHER)
                        .and(qGrnEntity.importRequestCode.containsIgnoreCase("YCNKQMS-FCIM-"))
                )
        );

        return new JPAQueryFactory(entityManager)
            .select(
                new QQmsMksItemsDTO(
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qItemEntity.uom,
                    qItemEntity.description,
                    qPackageEntity.itemQuantity.multiply(qPackageEntity.importPackageQuantity.doubleValue()).sum()
                )
            )
            .from(qPackageEntity)
            .leftJoin(qItemEntity).on(qPackageEntity.itemId.eq(qItemEntity.id))
            .join(qGrnEntity).on(qPackageEntity.grnCode.eq(qGrnEntity.grnCode)) // JOIN thay vì exists
            .where(builder)
            .groupBy(qItemEntity.productCode, qItemEntity.itemName, qItemEntity.uom, qItemEntity.description)
            .fetch();
    }


    public List<ApsMksItemsDTO> getTotalProductImportQuantityGroupByWoCodeAps() {
        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QGrnEntity qGrnEntity = QGrnEntity.grnEntity;
        JPAQuery<ApsMksItemsDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QApsMksItemsDTO(
                    qItemEntity.productCode,
                    qItemEntity.itemName,
                    qItemEntity.uom,
                    qGrnEntity.woCode,
                    qPackageEntity.itemQuantity.multiply(qPackageEntity.importPackageQuantity.doubleValue()).sum()
                )
            )
            .from(qPackageEntity)
            .join(qItemEntity)
            .on(qPackageEntity.itemId.eq(qItemEntity.id))
            .join(qGrnEntity)
            .on(qPackageEntity.grnCode.eq(qGrnEntity.grnCode))
            .groupBy(qItemEntity.productCode, qGrnEntity.woCode);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qPackageEntity.isActive.isTrue())
            .and(qItemEntity.isActive.isTrue())
            .and(qItemEntity.isActive.isTrue().or(qItemEntity.isActive.isNull()))
            .and(qGrnEntity.isActive.isTrue())
            .and(qGrnEntity.importType.eq(Constants.IMPORT_TYPE_PRODUCT));
        query.from(qPackageEntity).where(booleanBuilder);
        return query.fetch();
    }
}
