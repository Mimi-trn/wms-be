package com.facenet.wms.service;

import com.facenet.wms.domain.QInventoryFormItemEntity;
import com.facenet.wms.service.dto.InventoryFormItemDTO;
import com.facenet.wms.service.dto.QInventoryFormItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.PageResponse;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryFormItemService {

    @Autowired
    private EntityManager entityManager;

    public PageResponse<List<InventoryFormItemDTO>> getItemForInventory(PageFilterInput<InventoryFormItemDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        QInventoryFormItemEntity qInventoryFormEntity = QInventoryFormItemEntity.inventoryFormItemEntity;
        JPAQuery<InventoryFormItemDTO> query = new JPAQueryFactory(entityManager)
            .select(new QInventoryFormItemDTO(
                qInventoryFormEntity.id,
                qInventoryFormEntity.productCode,
                qInventoryFormEntity.itemName,
                qInventoryFormEntity.uom,
                qInventoryFormEntity.remainQuantity,
                qInventoryFormEntity.isActive,
                qInventoryFormEntity.inventoryFormCode,
                qInventoryFormEntity.auditQuantity,
                qInventoryFormEntity.differenceQuantity
            ))
            .from(qInventoryFormEntity);
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qInventoryFormEntity.isActive.isTrue());
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())) {
            booleanBuilder.and(qInventoryFormEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qInventoryFormEntity.itemName.containsIgnoreCase(input.getFilter().getItemName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())) {
            booleanBuilder.and(qInventoryFormEntity.uom.containsIgnoreCase(input.getFilter().getUom()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getInventoryFormCode())) {
            booleanBuilder.and(qInventoryFormEntity.inventoryFormCode.containsIgnoreCase(input.getFilter().getInventoryFormCode()));
        }
        query.where(booleanBuilder);
        List<InventoryFormItemDTO> result = query.fetch();
        long total = query.fetchCount();

        return new PageResponse<List<InventoryFormItemDTO>>()
            .data(result)
            .dataCount(total)
            .success();

    }

}
