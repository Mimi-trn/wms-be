package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QWTREntity;
import com.facenet.wms.repository.WtrRepository;
import com.facenet.wms.repository.custom.WtrCustomRepository;
import com.facenet.wms.service.dto.QWtrDTO;
import com.facenet.wms.service.dto.WtrDTO;
import com.facenet.wms.service.dto.WtrFilterDTO;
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
import java.time.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class WtrCustomRepositoryImpl implements WtrCustomRepository {

    private final WtrRepository wtrRepository;

    private final EntityManager entityManager;

    @Override
    public Page<WtrDTO> getAll(PageFilterInput<WtrFilterDTO> input, Pageable pageable) {
        QWTREntity qwtrEntity = QWTREntity.wTREntity;

        JPAQuery<WtrDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QWtrDTO(
                    qwtrEntity.id,
                    qwtrEntity.wtrCode,
                    qwtrEntity.transferRequestCode,
                    qwtrEntity.note,
                    qwtrEntity.wtrTypeId,
                    qwtrEntity.fromWhsCode,
                    qwtrEntity.toWhsCode,
                    qwtrEntity.sender,
                    qwtrEntity.receiver,
                    qwtrEntity.status,
                    qwtrEntity.createdAt,
                    qwtrEntity.createdBy,
                    qwtrEntity.updatedAt,
                    qwtrEntity.updatedBy,
                    qwtrEntity.transferDate,
                    qwtrEntity.receiveDate,
                    qwtrEntity.receivedDate,
                    qwtrEntity.bplName,
                    qwtrEntity.postDate,
                    qwtrEntity.docDate
                )
            )
            .from(qwtrEntity);

        String common = input.getCommon().trim();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qwtrEntity.wtrCode
                    .containsIgnoreCase(common)
                    .or(qwtrEntity.transferRequestCode.containsIgnoreCase(common))
                    .or(qwtrEntity.note.containsIgnoreCase(common))
                    .or(qwtrEntity.wtrTypeId.containsIgnoreCase(common))
                    .or(qwtrEntity.fromWhsCode.containsIgnoreCase(common))
                    .or(qwtrEntity.toWhsCode.containsIgnoreCase(common))
                    .or(qwtrEntity.sender.containsIgnoreCase(common))
                    .or(qwtrEntity.receiver.containsIgnoreCase(common))
            );
        }
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qwtrEntity.isActive.eq(true)).or(qwtrEntity.isActive.isNull());

        WtrFilterDTO filter = input.getFilter();
        if (filter.getBplName() != null) {
            booleanBuilder.and(qwtrEntity.bplName.eq(filter.getBplName()));
        }
        if (filter.getId() != null) {
            booleanBuilder.and(qwtrEntity.id.eq(filter.getId()));
        }
        if (filter.getWtrCode() != null) {
            booleanBuilder.and(qwtrEntity.wtrCode.containsIgnoreCase(filter.getWtrCode().trim()));
        }
        if (filter.getTransferRequestCode() != null) {
            booleanBuilder.and(qwtrEntity.transferRequestCode.containsIgnoreCase(filter.getTransferRequestCode().trim()));
        }
        if (filter.getNote() != null) {
            booleanBuilder.and(qwtrEntity.note.containsIgnoreCase(filter.getNote().trim()));
        }
        if (filter.getWtrTypeId() != null) {
            booleanBuilder.and(qwtrEntity.wtrTypeId.containsIgnoreCase(filter.getWtrTypeId().trim()));
        }
        if (filter.getFromWhsCode() != null) {
            booleanBuilder.and(qwtrEntity.fromWhsCode.containsIgnoreCase(filter.getFromWhsCode().trim()));
        }
        if (filter.getToWhsCode() != null) {
            booleanBuilder.and(qwtrEntity.toWhsCode.containsIgnoreCase(filter.getToWhsCode().trim()));
        }
        if (filter.getSender() != null) {
            booleanBuilder.and(qwtrEntity.sender.containsIgnoreCase(filter.getSender().trim()));
        }
        if (filter.getReceiver() != null) {
            booleanBuilder.and(qwtrEntity.receiver.containsIgnoreCase(filter.getReceiver().trim()));
        }
        if (filter.getCreatedAt() != null && filter.getCreatedAt().size() == 2) {
            Instant from = filter.getCreatedAt().get(0);
            Instant to = filter.getCreatedAt().get(1);
            booleanBuilder.and(qwtrEntity.createdAt.between(from, to));
        }
        if (filter.getCreatedAt() != null && filter.getCreatedAt().size() == 2) {
            Instant from = filter.getCreatedAt().get(0);
            Instant to = filter.getCreatedAt().get(1);
            booleanBuilder.and(qwtrEntity.createdAt.between(from, to));
        }
        if (filter.getCreatedAt() != null && filter.getCreatedAt().size() == 2) {
            Instant from = filter.getCreatedAt().get(0);
            Instant to = filter.getCreatedAt().get(1);
            booleanBuilder.and(qwtrEntity.createdAt.between(from, to));
        }

        if (!org.apache.commons.lang3.StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qwtrEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }

        query.where(booleanBuilder).orderBy(qwtrEntity.docDate.desc(), qwtrEntity.wtrCode.asc());
        List<WtrDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
