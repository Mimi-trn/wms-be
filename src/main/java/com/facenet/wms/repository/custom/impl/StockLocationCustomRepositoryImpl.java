package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QStockLocationEntity;
import com.facenet.wms.repository.custom.StockLocationCustomRepository;
import com.facenet.wms.service.dto.QStockLocationDTO;
import com.facenet.wms.service.dto.StockLocationDTO;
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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class StockLocationCustomRepositoryImpl implements StockLocationCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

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
        List<StockLocationDTO> result = query.fetch();

        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
