package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QWarehouseEntity;
import com.facenet.wms.domain.QWmsOwtr;
import com.facenet.wms.repository.OwtrRepository;
import com.facenet.wms.repository.custom.OwtrCustomRepository;
import com.facenet.wms.service.dto.OwtrDTO;
import com.facenet.wms.service.dto.OwtrItemDTO;
import com.facenet.wms.service.dto.QOwtrDTO;
import com.facenet.wms.service.dto.QOwtrItemDTO;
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
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class OwtrCustomRepositoryImpl implements OwtrCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private OwtrRepository owtrRepository;

    @Override
    public Page<OwtrDTO> getAll(PageFilterInput<OwtrDTO> input, Pageable pageable) {
        QWmsOwtr qWmsOwtr = QWmsOwtr.wmsOwtr;
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        QWarehouseEntity fromWarehouse = new QWarehouseEntity("fromWarehouse");
        QWarehouseEntity toWarehouse = new QWarehouseEntity("toWarehouse");

        JPAQuery<OwtrDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QOwtrDTO(
                    qWmsOwtr.wmsOwtrId.docEntry,
                    qWmsOwtr.transferCode,
                    qWmsOwtr.transferRequestCode,
                    qWmsOwtr.createdAt,
                    qWmsOwtr.updatedAt,
                    qWmsOwtr.docDate,
                    qWmsOwtr.isActive,
                    qWmsOwtr.wtrType,
                    qWmsOwtr.wtrTypeId,
                    qWmsOwtr.sender,
                    qWmsOwtr.note,
                    qWmsOwtr.fromWhsCode,
                    qWmsOwtr.toWhsCode
                )
            )
            .from(qWmsOwtr)
            .join(fromWarehouse)
            .on(qWmsOwtr.fromWhsCode.equalsIgnoreCase(fromWarehouse.warehouseCode))
            .join(toWarehouse)
            .on(qWmsOwtr.toWhsCode.equalsIgnoreCase(toWarehouse.warehouseCode))
            .groupBy(qWmsOwtr.transferCode)
            .limit(1);

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        booleanBuilder.and(qWmsOwtr.isActive.eq(true));

        // search common
        if (!input.getCommon().isEmpty() ) {
            String common = input.getCommon();
            booleanBuilder.and(qWmsOwtr.transferCode.equalsIgnoreCase(common))
                .or(qWmsOwtr.transferRequestCode.equalsIgnoreCase(common))
                .or(qWmsOwtr.wtrTypeId.equalsIgnoreCase(common))
                .or(qWmsOwtr.note.equalsIgnoreCase(common))
                .or(qWmsOwtr.sender.equalsIgnoreCase(common));
        }

        //search filter
        if (!StringUtils.isEmpty(input.getFilter().getTransferCode())) {
            booleanBuilder.and(qWmsOwtr.transferCode.eq(input.getFilter().getTransferCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getTransferRequestCode())) {
            booleanBuilder.and(qWmsOwtr.transferRequestCode.eq(input.getFilter().getTransferRequestCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getWtrTypeId())) {
            booleanBuilder.and(qWmsOwtr.fromWhsCode.eq(input.getFilter().getWtrTypeId()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getNote())) {
            booleanBuilder.and(qWmsOwtr.fromWhsCode.eq(input.getFilter().getNote()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getSender())) {
            booleanBuilder.and(qWmsOwtr.fromWhsCode.eq(input.getFilter().getSender()));
        }

        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qWmsOwtr, input.getSortProperty());
            //            if (input.getSortProperty().equals("createAt")) {
            //                fieldPath = Expressions.path(Object.class, qWmsOwtr, input.getSortProperty());
            //            } else if (input.getSortProperty().equals("transferCode") || input.getSortProperty().equals("transferRequestCode")) {
            //                fieldPath = Expressions.path(Object.class, qWmsOwtr, input.getSortProperty());
            //            } else {
            //                fieldPath = Expressions.path(Object.class, qWmsOwtr, input.getSortProperty());
            //            }
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        if (input.getSortProperty() == null || input.getSortProperty().isEmpty()) {
            query.orderBy(qWmsOwtr.docDate.desc(), qWmsOwtr.docNum.asc());
        }
        query.where(booleanBuilder);
        List<OwtrDTO> list = query.fetch();

        return new PageImpl<>(list, pageable, query.fetchCount());
    }

    @Override
    public OwtrDTO getDetail(String transferCode) {
        QWmsOwtr qWmsOwtr = QWmsOwtr.wmsOwtr;
        QWarehouseEntity fromWarehouse = new QWarehouseEntity("fromWarehouse");
        QWarehouseEntity toWarehouse = new QWarehouseEntity("toWarehouse");

        JPAQuery<OwtrDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QOwtrDTO(
                    qWmsOwtr.wmsOwtrId.docEntry,
                    qWmsOwtr.transferCode,
                    qWmsOwtr.transferRequestCode,
                    qWmsOwtr.createdAt,
                    qWmsOwtr.updatedAt,
                    qWmsOwtr.docDate,
                    qWmsOwtr.isActive,
                    qWmsOwtr.wtrType,
                    qWmsOwtr.wtrTypeId,
                    qWmsOwtr.sender,
                    qWmsOwtr.note,
                    qWmsOwtr.fromWhsCode,
                    qWmsOwtr.toWhsCode
                )
            )
            .from(qWmsOwtr)
            .join(fromWarehouse)
            .on(qWmsOwtr.fromWhsCode.equalsIgnoreCase(fromWarehouse.warehouseCode))
            .join(toWarehouse)
            .on(qWmsOwtr.toWhsCode.equalsIgnoreCase(toWarehouse.warehouseCode))
            .groupBy(qWmsOwtr.transferCode)
            .limit(1);

        BooleanBuilder boolBuilder = new BooleanBuilder();
        boolBuilder.and(qWmsOwtr.isActive.eq(true)).and(qWmsOwtr.transferCode.equalsIgnoreCase(transferCode));

        query.where(boolBuilder);
        OwtrDTO owtrDTO = query.fetchOne();
        if (owtrDTO == null) {
            return null;
        }
        owtrDTO.setItems(getItemsForTransferCode(transferCode));
        return owtrDTO;
    }

    private List<OwtrItemDTO> getItemsForTransferCode(String transferCode) {
        QWmsOwtr qWmsOwtr = QWmsOwtr.wmsOwtr;

        JPAQuery<OwtrItemDTO> itemQuery = new JPAQueryFactory(entityManager)
            .select(
                new QOwtrItemDTO(
                    qWmsOwtr.wmsOwtrId,
                    qWmsOwtr.itemCode,
                    qWmsOwtr.itemName,
                    qWmsOwtr.uom,
                    qWmsOwtr.quantity
                )
            )
            .from(qWmsOwtr)
            .where(qWmsOwtr.isActive.eq(true).and(qWmsOwtr.transferCode.equalsIgnoreCase(transferCode)));

        return itemQuery.fetch();
    }
}
