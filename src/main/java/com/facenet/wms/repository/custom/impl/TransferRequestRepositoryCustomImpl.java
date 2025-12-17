package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QTransferRequestEntity;
import com.facenet.wms.repository.custom.TransferRequestRepositoryCustom;
import com.facenet.wms.service.dto.QTransferRequestDTO;
import com.facenet.wms.service.dto.TransferRequestDTO;
import com.facenet.wms.service.dto.TransferRequestFilterDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.nimbusds.oauth2.sdk.util.StringUtils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.*;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class TransferRequestRepositoryCustomImpl implements TransferRequestRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<TransferRequestDTO> getAllTransferRequests(PageFilterInput<TransferRequestFilterDTO> input, Pageable pageable) {
        QTransferRequestEntity qTransferRequestEntity = QTransferRequestEntity.transferRequestEntity;

        JPAQuery<TransferRequestDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QTransferRequestDTO(
                    qTransferRequestEntity.id,
                    qTransferRequestEntity.isActive,
                    qTransferRequestEntity.createdBy,
                    qTransferRequestEntity.createdAt,
                    qTransferRequestEntity.updatedBy,
                    qTransferRequestEntity.updatedAt,
                    qTransferRequestEntity.transferRequestCode,
                    qTransferRequestEntity.fromWarehouseCode,
                    qTransferRequestEntity.toWarehouseCode,
                    qTransferRequestEntity.sender,
                    qTransferRequestEntity.receiver,
                    qTransferRequestEntity.note,
                    qTransferRequestEntity.wtrType,
                    qTransferRequestEntity.wtrTypeId,
                    qTransferRequestEntity.transferDate,
                    qTransferRequestEntity.receiveDate,
                    qTransferRequestEntity.status
                )
            )
            .from(qTransferRequestEntity);

        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qTransferRequestEntity.isActive.eq(true));

        // ... Các phần trên giữ nguyên

        TransferRequestFilterDTO filter = input.getFilter();
        if (filter != null) {
            if (StringUtils.isNotBlank(filter.getTransferRequestCode())) {
                builder.and(qTransferRequestEntity.transferRequestCode.containsIgnoreCase(filter.getTransferRequestCode()));
            }
            if (StringUtils.isNotBlank(filter.getFromWarehouseCode())) {
                builder.and(qTransferRequestEntity.fromWarehouseCode.containsIgnoreCase(filter.getFromWarehouseCode()));
            }
            if (StringUtils.isNotBlank(filter.getToWarehouseCode())) {
                builder.and(qTransferRequestEntity.toWarehouseCode.containsIgnoreCase(filter.getToWarehouseCode()));
            }
            if (StringUtils.isNotBlank(filter.getSender())) {
                builder.and(qTransferRequestEntity.sender.containsIgnoreCase(filter.getSender()));
            }
            if (StringUtils.isNotBlank(filter.getNote())) {
                builder.and(qTransferRequestEntity.note.containsIgnoreCase(filter.getNote()));
            }
            if (filter.getWtrType() != null) {
                builder.and(qTransferRequestEntity.wtrType.eq(filter.getWtrType()));
            }
            if (StringUtils.isNotBlank(filter.getWtrTypeId())) {
                builder.and(qTransferRequestEntity.wtrTypeId.containsIgnoreCase(filter.getWtrTypeId()));
            }
            if (filter.getCreatedAt() != null && filter.getCreatedAt().size() == 2) {
                Instant from = filter.getCreatedAt().get(0);
                Instant to = filter.getCreatedAt().get(1);
                builder.and(qTransferRequestEntity.createdAt.between(from, to));
            }
            if (filter.getUpdatedAt() != null && filter.getUpdatedAt().size() == 2) {
                Instant from = filter.getUpdatedAt().get(0);
                Instant to = filter.getUpdatedAt().get(1);
                builder.and(qTransferRequestEntity.updatedAt.between(from, to));
            }
        }

        //  Xử lý `common`
        if (StringUtils.isNotBlank(input.getCommon())) {
            String keyword = input.getCommon().trim();
            builder.and(
                qTransferRequestEntity.transferRequestCode
                    .containsIgnoreCase(keyword)
                    .or(qTransferRequestEntity.sender.containsIgnoreCase(keyword))
                    .or(qTransferRequestEntity.note.containsIgnoreCase(keyword))
                    .or(qTransferRequestEntity.wtrTypeId.containsIgnoreCase(keyword))
            );
        }

        //  Sắp xếp
        if (StringUtils.isNotBlank(input.getSortProperty())) {
            String sortField = input.getSortProperty();
            Order order = "ASC".equalsIgnoreCase(input.getSortOrder()) ? Order.ASC : Order.DESC;

            PathBuilder<Object> entityPath = new PathBuilder<>(Object.class, qTransferRequestEntity.getMetadata());
            query.orderBy(new OrderSpecifier<>(order, entityPath.get(sortField, Comparable.class)));
        }

        query.where(builder);

        // Xử lý phân trang
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        List<TransferRequestDTO> list = query.fetch();
        long total = query.fetchCount();

        return new PageImpl<>(list, pageable, total);
    }
}
