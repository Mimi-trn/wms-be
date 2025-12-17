package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QInventoryFormEntity;
import com.facenet.wms.domain.QWarehouseEntity;
import com.facenet.wms.repository.custom.InventoryFormCustomRepository;
import com.facenet.wms.service.dto.InventoryFormDTO;
import com.facenet.wms.service.dto.QInventoryFormDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.utils.Utils;
import com.querydsl.core.BooleanBuilder;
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
public class InventoryFormImplRepository implements InventoryFormCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<InventoryFormDTO> getAll(PageFilterInput<InventoryFormDTO> input, Pageable pageable) {
        QInventoryFormEntity qInventoryFormEntity = QInventoryFormEntity.inventoryFormEntity;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<InventoryFormDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QInventoryFormDTO(
                    qInventoryFormEntity.id,
                    qInventoryFormEntity.inventoryFormCode,
                    qInventoryFormEntity.inventoryType,
                    qInventoryFormEntity.conclusion,
                    qInventoryFormEntity.requestAt,
                    qWarehouseEntity.warehouseName,
                    qInventoryFormEntity.conclusion,
                    qInventoryFormEntity.refusalReason,
                    qInventoryFormEntity.recallReason,
                    qInventoryFormEntity.isProcessed,
                    qInventoryFormEntity.conclusion,
                    qInventoryFormEntity.status,
                    qInventoryFormEntity.createdBy,
                    qInventoryFormEntity.createdAt,
                    qInventoryFormEntity.updatedAt
                )
            )
            .from(qInventoryFormEntity)
            .join(qWarehouseEntity)
            .on(qWarehouseEntity.warehouseId.eq(qInventoryFormEntity.warehouseId))
            ;
        String common = input.getCommon();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {

        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qInventoryFormEntity.isActive.isTrue());

        if (input.getFilter().getStatus() != null) {
            booleanBuilder.and(
                qInventoryFormEntity.status.eq(input.getFilter().getStatus())
            );
        }
        if (input.getFilter().getInventoryType() != null) {

        }
        if (input.getFilter().getId() != null) {
            booleanBuilder.and(
                qInventoryFormEntity.id.eq(input.getFilter().getId())
            );
        }
        if (input.getFilter().getIsProcessed() != null) {
            booleanBuilder.and(
                qInventoryFormEntity.isProcessed.eq(input.getFilter().getIsProcessed())
            );
        }

        if (!StringUtils.isEmpty(input.getFilter().getInventoryFormCode())){
            booleanBuilder.and(qInventoryFormEntity.inventoryFormCode.containsIgnoreCase(input.getFilter().getInventoryFormCode()));
        }

        if (!StringUtils.isEmpty(input.getFilter().getConclusion())){
            booleanBuilder.and(qInventoryFormEntity.conclusion.containsIgnoreCase(input.getFilter().getConclusion()));
        }

        if (!StringUtils.isEmpty(input.getFilter().getCreatedBy())){
            booleanBuilder.and(qInventoryFormEntity.createdBy.containsIgnoreCase(input.getFilter().getCreatedBy()));
        }
        if (input.getFilter().getCreatedAt() != null) {
            booleanBuilder.and(
                qInventoryFormEntity.createdAt.goe(Utils.startOfDay(input.getFilter().getCreatedAt()))
            );
        }
        if (input.getFilter().getCreatedAt2() != null) {
            booleanBuilder.and(
                qInventoryFormEntity.createdAt.loe(Utils.endOfDay(input.getFilter().getCreatedAt()))
            );
        }
        if (input.getFilter().getUpdatedAt() != null) {
            booleanBuilder.and(
                qInventoryFormEntity.updatedAt.goe(Utils.startOfDay(input.getFilter().getUpdatedAt()))
            );
        }
        if (input.getFilter().getUpdatedAt2() != null) {
            booleanBuilder.and(
                qInventoryFormEntity.updatedAt.loe(Utils.endOfDay(input.getFilter().getUpdatedAt2()))
            );
        }

        query.where(booleanBuilder).orderBy(qInventoryFormEntity.id.desc());
        List<InventoryFormDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
