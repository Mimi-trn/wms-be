package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.VendorCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.mapper.VendorMapper;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.*;
import java.util.List;

@Repository
public class VendorCustomRepositoryImpl implements VendorCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    VendorMapper vendorMapper;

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
    public Page<VendorDTO> getAllByItemCode(PageFilterInput<VendorDTO> input, Pageable pageable, String productCode) {
        QVendorEntity qVendorEntity = QVendorEntity.vendorEntity;
        QVendorCoittEntity qVendorCoittEntity = QVendorCoittEntity.vendorCoittEntity;
        JPAQuery<VendorEntity> query = new JPAQueryFactory(entityManager)
            .selectFrom(qVendorEntity)
            .innerJoin(qVendorCoittEntity)
            .on(qVendorEntity.vendorCode.equalsIgnoreCase(qVendorCoittEntity.vendorCode)
                .and(qVendorCoittEntity.itemCode.equalsIgnoreCase(productCode)));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qVendorEntity.isActive.eq(true));
        if (!StringUtils.isEmpty(input.getFilter().getVendorCode())) {
            booleanBuilder.and(
                qVendorEntity.vendorCode.containsIgnoreCase(input.getFilter().getVendorCode().trim())
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getVendorName())) {
            booleanBuilder.and(
                qVendorEntity.vendorName.containsIgnoreCase(input.getFilter().getVendorName().trim())
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getOtherName())) {
            booleanBuilder.and(
                qVendorEntity.otherName.containsIgnoreCase(input.getFilter().getOtherName().trim())
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getEmail())) {
            booleanBuilder.and(
                qVendorEntity.email.containsIgnoreCase(input.getFilter().getEmail().trim())
            );
        }
        if (!StringUtils.isEmpty(input.getFilter().getAddress())) {
            booleanBuilder.and(
                qVendorEntity.address.containsIgnoreCase(input.getFilter().getAddress().trim())
            );
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qVendorEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<VendorDTO> list = vendorMapper.toDto(query.fetch());
        return new PageImpl<>(list, pageable, query.fetchCount());
    }
}
