package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QWarehouseEntity;
import com.facenet.wms.domain.WarehouseEntity;
import com.facenet.wms.repository.custom.WarehouseCustomRepository;
import com.facenet.wms.service.dto.WarehouseDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.LinkedList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class WarehouseCustomRepositoryImpl implements WarehouseCustomRepository {

    Logger logger = LoggerFactory.getLogger(WarehouseCustomRepositoryImpl.class);
    private final EntityManager entityManager;

    public WarehouseCustomRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<WarehouseEntity> getAll(PageFilterInput<WarehouseDTO> input, Pageable pageable) {
        WarehouseDTO filter = input.getFilter();
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;

        JPAQuery<WarehouseEntity> query = new JPAQueryFactory(entityManager).selectFrom(qWarehouseEntity);

        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        //List<WarehouseEntity> result = query.fetch();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qWarehouseEntity.isActive.isTrue());
        if (!StringUtils.isEmpty(input.getCommon())) {
            booleanBuilder.and(
                qWarehouseEntity.warehouseCode
                    .containsIgnoreCase(input.getCommon())
                    .or(qWarehouseEntity.warehouseName.containsIgnoreCase(input.getCommon()))
                    .or(qWarehouseEntity.warehouseCode.containsIgnoreCase(input.getCommon()))
                    .or(qWarehouseEntity.description.containsIgnoreCase(input.getCommon()))
            );
        }
        if (!StringUtils.isEmpty(filter.getDescription())) {
            booleanBuilder.and(qWarehouseEntity.description.containsIgnoreCase(filter.getDescription()));
        }
        if (!StringUtils.isEmpty(filter.getWarehouseCode())) {
            booleanBuilder.and(qWarehouseEntity.warehouseCode.containsIgnoreCase(filter.getWarehouseCode()));
        }
        if (!StringUtils.isEmpty(filter.getWarehouseName())) {
            booleanBuilder.and(qWarehouseEntity.warehouseName.containsIgnoreCase(filter.getWarehouseName()));
        }
        List<OrderSpecifier> orderBy = new LinkedList<>();
        orderBy.add(qWarehouseEntity.status.asc());

        if (!StringUtils.isEmpty(input.getSortProperty())) {
            orderBy.remove(0);
            Path<Object> fieldPath = Expressions.path(Object.class, qWarehouseEntity, input.getSortProperty());
            query.orderBy(new OrderSpecifier(Order.valueOf(input.getSortOrder()), fieldPath));
        }

        query.where(booleanBuilder).groupBy(qWarehouseEntity);
        List<WarehouseEntity> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
