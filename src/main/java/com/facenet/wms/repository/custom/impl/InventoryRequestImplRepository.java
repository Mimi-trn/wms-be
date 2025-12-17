package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QInventoryRequestEntity;
import com.facenet.wms.domain.QWarehouseEntity;
import com.facenet.wms.repository.custom.InventoryRequestCustomRepository;
import com.facenet.wms.security.AuthoritiesConstants;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.InventoryRequestDTO;
import com.facenet.wms.service.dto.QInventoryRequestDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
public class InventoryRequestImplRepository implements InventoryRequestCustomRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<InventoryRequestDTO> getAll(PageFilterInput<InventoryRequestDTO> input, Pageable pageable) {
        QInventoryRequestEntity qInventoryRequestEntity = QInventoryRequestEntity.inventoryRequestEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<InventoryRequestDTO> query = new JPAQueryFactory(entityManager)
            .select(new QInventoryRequestDTO(
                qInventoryRequestEntity.id,
                qInventoryRequestEntity.inventoryRequestCode,
                qWarehouseEntity.warehouseId,
                qWarehouseEntity.warehouseCode,
                qWarehouseEntity.warehouseName,
                qInventoryRequestEntity.inventoryType,
                qInventoryRequestEntity.requesterName,
                qInventoryRequestEntity.requestAt,
                qInventoryRequestEntity.refusalReason,
                qInventoryRequestEntity.recallReason,
                qInventoryRequestEntity.content,
                qInventoryRequestEntity.status,
                qInventoryRequestEntity.createdAt,
                qInventoryRequestEntity.updatedAt
            ))
            .from(qInventoryRequestEntity)
            .join(qWarehouseEntity).on(qWarehouseEntity.warehouseId.eq(qInventoryRequestEntity.warehouseId))
            ;
        String common = input.getCommon();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qInventoryRequestEntity.inventoryRequestCode.containsIgnoreCase(common)
                    .or(qWarehouseEntity.warehouseCode.containsIgnoreCase(common))
                    .or(qWarehouseEntity.warehouseName.containsIgnoreCase(common))
                    .or(qInventoryRequestEntity.requesterName.containsIgnoreCase(common))
                    .or(qInventoryRequestEntity.content.containsIgnoreCase(common))
            );
        }
        if (!SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.ADMIN) && !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.CHIEF_ACCOUNTANT) && !SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.FCIM_ADMIN)) {
            booleanBuilder.and(qInventoryRequestEntity.status.ne(0));
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qInventoryRequestEntity.isActive.isTrue());
        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.status.eq(input.getFilter().getStatus())
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getInventoryRequestCode())){
            booleanBuilder.and(qInventoryRequestEntity.inventoryRequestCode.containsIgnoreCase(input.getFilter().getInventoryRequestCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseName())){
            booleanBuilder.and(qWarehouseEntity.warehouseId.eq(Integer.valueOf(input.getFilter().getWarehouseName())));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())){
            booleanBuilder.and(qWarehouseEntity.warehouseCode.containsIgnoreCase(input.getFilter().getWarehouseCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getContent())){
            booleanBuilder.and(qInventoryRequestEntity.content.containsIgnoreCase(input.getFilter().getContent()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getRequesterName())){
            booleanBuilder.and(qInventoryRequestEntity.requesterName.containsIgnoreCase(input.getFilter().getRequesterName()));
        }
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.id.eq(input.getFilter().getId())
            );
        }
        if (input.getFilter().getInventoryType() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.inventoryType.eq(input.getFilter().getInventoryType())
            );
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.createdAt.goe(Utils.startOfDay(input.getFilter().getCreatedAt()))
            );
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.createdAt.loe(Utils.endOfDay(input.getFilter().getCreatedAt()))
            );
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.updatedAt.goe(Utils.startOfDay(input.getFilter().getUpdatedAt()))
            );
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.updatedAt.loe(Utils.endOfDay(input.getFilter().getUpdatedAt2()))
            );
        }
        if (input.getFilter().getRequestAt() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.requestAt.goe(Utils.startOfDay(input.getFilter().getRequestAt()))
            );
        }
        if (input.getFilter().getRequestAt2() != null) {
            booleanBuilder.and(
                qInventoryRequestEntity.requestAt.loe(Utils.endOfDay(input.getFilter().getRequestAt2()))
            );
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath;
            if (
                input.getSortProperty().equals("warehouseName")
            ) {
                fieldPath = Expressions.path(Object.class, qWarehouseEntity, "warehouseName");
            }
//            else if (
//                input.getSortProperty().equals("requesterName")
//            ) {
//                fieldPath = Expressions.path(Object.class, qEmployeeEntity, "employeeName");
//            }
            else {
                fieldPath = Expressions.path(Object.class, qInventoryRequestEntity, input.getSortProperty());
            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<InventoryRequestDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
