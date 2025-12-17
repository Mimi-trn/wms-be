package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.custom.BomBodyCardMaterialCustomRepository;
import com.facenet.wms.service.dto.BomBodyCardMaterialDTO;
import com.facenet.wms.service.dto.QBomBodyCardMaterialDTO;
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

import java.util.List;

@Repository
public class BomBodyCardMaterialRepositoryImpl implements BomBodyCardMaterialCustomRepository {
    @PersistenceContext
    private EntityManager em;


    @Override
    public Page<BomBodyCardMaterialsEntity> getAll(PageFilterInput<BomBodyCardMaterialDTO> input, Pageable pageable) {
        QBomBodyCardMaterialsEntity qBomBodyCardMaterialsEntity = QBomBodyCardMaterialsEntity.bomBodyCardMaterialsEntity;
        QBomBodyCardsEntity qBomBodyCardsEntity = QBomBodyCardsEntity.bomBodyCardsEntity;
        QProductionRequirementsEntity qProductionRequirementsEntity = QProductionRequirementsEntity.productionRequirementsEntity;
        QTechFormsEntity qTechFormsEntity = QTechFormsEntity.techFormsEntity;
        JPAQuery<BomBodyCardMaterialsEntity> query = new JPAQueryFactory(em).select(qBomBodyCardMaterialsEntity)
            .from(qBomBodyCardMaterialsEntity)
            .leftJoin(qBomBodyCardsEntity).on(qBomBodyCardMaterialsEntity.bomBodyCardId.eq(qBomBodyCardsEntity.id))
            .leftJoin(qProductionRequirementsEntity).on(qBomBodyCardsEntity.id.eq(qProductionRequirementsEntity.bomBcId))
            .leftJoin(qTechFormsEntity).on(qProductionRequirementsEntity.techFormId.eq(qTechFormsEntity.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (!StringUtils.isEmpty(input.getFilter().getMaterialCode())){
            booleanBuilder.and(qBomBodyCardMaterialsEntity.materialCode.containsIgnoreCase(input.getFilter().getMaterialCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getMaterialName())){
            booleanBuilder.and(qBomBodyCardMaterialsEntity.materialName.containsIgnoreCase(input.getFilter().getMaterialName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())){
            booleanBuilder.and(qBomBodyCardMaterialsEntity.uom.containsIgnoreCase(input.getFilter().getUom()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getMaterialTechName())){
            booleanBuilder.and(qBomBodyCardMaterialsEntity.materialTechName.containsIgnoreCase(input.getFilter().getMaterialTechName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getTechFormCode())){
            booleanBuilder.and(qTechFormsEntity.techFormCode.containsIgnoreCase(input.getFilter().getTechFormCode()));
        }
        if (input.getFilter().getTechFormId() != null){
            booleanBuilder.and(qTechFormsEntity.id.eq(input.getFilter().getTechFormId()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qBomBodyCardMaterialsEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<BomBodyCardMaterialsEntity> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
    @Override
    public Page<BomBodyCardMaterialDTO> getByTechFormCodeAndMaterialCode(Integer techFormId, String materialCode){
        QBomBodyCardMaterialsEntity qBomBodyCardMaterialsEntity = QBomBodyCardMaterialsEntity.bomBodyCardMaterialsEntity;
        QBomBodyCardsEntity qBomBodyCardsEntity = QBomBodyCardsEntity.bomBodyCardsEntity;
        QProductionRequirementsEntity qProductionRequirementsEntity = QProductionRequirementsEntity.productionRequirementsEntity;
        QTechFormsEntity qTechFormsEntity = QTechFormsEntity.techFormsEntity;
        Pageable pageable = Pageable.unpaged();
        JPAQuery<BomBodyCardMaterialDTO> query = new JPAQueryFactory(em)
            .select(
                new QBomBodyCardMaterialDTO(
                    qBomBodyCardMaterialsEntity.classify,
                    qBomBodyCardMaterialsEntity.materialCode,
                    qBomBodyCardMaterialsEntity.materialName,
                    qBomBodyCardMaterialsEntity.materialTechName,
                    qBomBodyCardMaterialsEntity.quantity.sum(),
                    qBomBodyCardMaterialsEntity.quota,
                    qBomBodyCardMaterialsEntity.remarks,
                    qBomBodyCardMaterialsEntity.uom,
                    qBomBodyCardMaterialsEntity.version,
                    qBomBodyCardMaterialsEntity.bomBodyCardId,
                    qTechFormsEntity.techFormCode,
                    qTechFormsEntity.id
                )
            )
            .from(qBomBodyCardMaterialsEntity)
            .leftJoin(qBomBodyCardsEntity).on(qBomBodyCardMaterialsEntity.bomBodyCardId.eq(qBomBodyCardsEntity.id))
            .leftJoin(qProductionRequirementsEntity).on(qBomBodyCardsEntity.id.eq(qProductionRequirementsEntity.bomBcId))
            .leftJoin(qTechFormsEntity).on(qProductionRequirementsEntity.techFormId.eq(qTechFormsEntity.id));
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qBomBodyCardMaterialsEntity.materialCode.equalsIgnoreCase(materialCode));
        booleanBuilder.and(qTechFormsEntity.status.goe(4));
        booleanBuilder.and(qTechFormsEntity.id.eq(techFormId));
        query.where(booleanBuilder).groupBy(qTechFormsEntity.techFormCode, qBomBodyCardMaterialsEntity.materialCode);
        List<BomBodyCardMaterialDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    @Override
    public Page<ProductionRequirementItemsEntity> getProductionRequirementItemsEntity(PageFilterInput<BomBodyCardMaterialDTO> input, Pageable pageable) {
        QProductionRequirementItemsEntity qProductionRequirementItemsEntity = QProductionRequirementItemsEntity.productionRequirementItemsEntity;
        JPAQuery<ProductionRequirementItemsEntity> query = new JPAQueryFactory(em).select(qProductionRequirementItemsEntity)
            .from(qProductionRequirementItemsEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        if (!StringUtils.isEmpty(input.getFilter().getMaterialCode())){
            booleanBuilder.and(qProductionRequirementItemsEntity.materialCode.containsIgnoreCase(input.getFilter().getMaterialCode()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getMaterialName())){
            booleanBuilder.and(qProductionRequirementItemsEntity.materialName.containsIgnoreCase(input.getFilter().getMaterialName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getUom())){
            booleanBuilder.and(qProductionRequirementItemsEntity.unit.containsIgnoreCase(input.getFilter().getUom()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getMaterialTechName())){
            booleanBuilder.and(qProductionRequirementItemsEntity.materialTechName.containsIgnoreCase(input.getFilter().getMaterialTechName()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getTechFormCode())){
            booleanBuilder.and(qProductionRequirementItemsEntity.techFormCode.containsIgnoreCase(input.getFilter().getTechFormCode()));
        }
        if (input.getFilter().getTechFormId() != null){
            booleanBuilder.and(qProductionRequirementItemsEntity.techFormId.eq(input.getFilter().getTechFormId()));
        }
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qProductionRequirementItemsEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<ProductionRequirementItemsEntity> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
