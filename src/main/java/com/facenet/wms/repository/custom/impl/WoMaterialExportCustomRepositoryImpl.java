package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QWorkOrderItemEntity;
import com.facenet.wms.repository.custom.WoMaterialExportCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.*;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class WoMaterialExportCustomRepositoryImpl implements WoMaterialExportCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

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
    public Page<WorkOrderItemDTO> getAllMaterial(PageFilterInput<WorkOrderItemDTO> filterInput, Pageable pageable) {
        QWorkOrderItemEntity qWorkOrderItemEntity = QWorkOrderItemEntity.workOrderItemEntity;

        JPAQuery<WorkOrderItemDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QWorkOrderItemDTO(
                    qWorkOrderItemEntity.id,
                    qWorkOrderItemEntity.woCode,
                    qWorkOrderItemEntity.itemCode,
                    qWorkOrderItemEntity.itemName,
                    qWorkOrderItemEntity.uom,
                    qWorkOrderItemEntity.requestQuantity
                )
            )
            .from(qWorkOrderItemEntity)
            ;
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(filterInput.getFilter().getWoCode())) {
            booleanBuilder.and(qWorkOrderItemEntity.woCode.containsIgnoreCase(filterInput.getFilter().getWoCode().trim()));
        }
        query.where(booleanBuilder);
        List<WorkOrderItemDTO> woMaterialExportDTOList = query.fetch();

        return new PageImpl<>(woMaterialExportDTOList, pageable, query.fetchCount());

    }
}
