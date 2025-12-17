package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QWorkOrderEntity;
import com.facenet.wms.repository.custom.WoProductExportCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.*;
import java.util.List;

@Repository
public class WoProductExportCustomRepositoryImpl implements WoProductExportCustomRepository {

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
    public Page<WorkOrderDTO> getAllProduct(PageFilterInput<WorkOrderDTO> filterInput, Pageable pageable) {
        QWorkOrderEntity qWorkOrderEntity = QWorkOrderEntity.workOrderEntity;
        JPAQuery<WorkOrderDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QWorkOrderDTO(
                    qWorkOrderEntity.id,
                    qWorkOrderEntity.woCode,
                    qWorkOrderEntity.productCode,
                    qWorkOrderEntity.productName,
                    qWorkOrderEntity.uom,
                    qWorkOrderEntity.startDate,
                    qWorkOrderEntity.endDate,
                    qWorkOrderEntity.status
                )
            )
            .from(qWorkOrderEntity)
            ;

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (filterInput.getFilter().getWoCode() != null || !filterInput.getFilter().getWoCode().isEmpty()) {
            booleanBuilder.and(qWorkOrderEntity.woCode.eq(filterInput.getFilter().getWoCode().trim()));
        }

        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        query.where(booleanBuilder);
        List<WorkOrderDTO> workOrderDTOList = query.fetch();
        return new PageImpl<>(workOrderDTOList, pageable, query.fetchCount());
    }

}
