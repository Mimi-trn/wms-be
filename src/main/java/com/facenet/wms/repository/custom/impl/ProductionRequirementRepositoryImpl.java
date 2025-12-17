package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.ProductionRequirementsEntity;
import com.facenet.wms.domain.QProductionRequirementsEntity;
import com.facenet.wms.repository.custom.ProductionRequirementCustomRepository;
import com.facenet.wms.service.dto.ProductionRequirementsDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.*;
import java.util.List;
@Repository
public class ProductionRequirementRepositoryImpl implements ProductionRequirementCustomRepository {
    @PersistenceContext
    private EntityManager em;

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
    public Page<ProductionRequirementsEntity> getAll(PageFilterInput<ProductionRequirementsDTO> input, Pageable pageable) {
        QProductionRequirementsEntity qProductionRequirementsEntity = QProductionRequirementsEntity.productionRequirementsEntity;
        JPAQuery<ProductionRequirementsEntity> query = new JPAQueryFactory(em).select(qProductionRequirementsEntity).from(qProductionRequirementsEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qProductionRequirementsEntity.isActive.eq(true));
        if (!StringUtils.isEmpty(input.getFilter().getProductionCode())){
            booleanBuilder.and(qProductionRequirementsEntity.productionCode.containsIgnoreCase(input.getFilter().getProductionCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getSalesOrderCode())){
            booleanBuilder.and(qProductionRequirementsEntity.salesOrderCode.containsIgnoreCase(input.getFilter().getSalesOrderCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomerCode())){
            booleanBuilder.and(qProductionRequirementsEntity.customerCode.containsIgnoreCase(input.getFilter().getCustomerCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCustomer())){
            booleanBuilder.and(qProductionRequirementsEntity.customer.containsIgnoreCase(input.getFilter().getCustomer()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getProductCode())){
            booleanBuilder.and(qProductionRequirementsEntity.productCode.containsIgnoreCase(input.getFilter().getProductCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getCardName())){
            booleanBuilder.and(qProductionRequirementsEntity.cardName.containsIgnoreCase(input.getFilter().getCardName()));
        }
        if (input.getFilter().getDeliveryAt() != null) {
            booleanBuilder.and(qProductionRequirementsEntity.deliveryAt.after(startOfDay(input.getFilter().getDeliveryAt())));
        }
        if (input.getFilter().getDeliveryAt2() != null) {
            booleanBuilder.and(qProductionRequirementsEntity.deliveryAt.before(endOfDay(input.getFilter().getDeliveryAt2())));
        }
        if (input.getFilter().getTechFormId() != null) {
            booleanBuilder.and(qProductionRequirementsEntity.techFormId.eq(input.getFilter().getTechFormId()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qProductionRequirementsEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<ProductionRequirementsEntity> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
