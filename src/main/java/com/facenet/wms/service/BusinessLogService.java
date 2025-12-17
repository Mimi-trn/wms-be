package com.facenet.wms.service;

import com.facenet.wms.domain.QWmsBusinessDetailLogEntity;
import com.facenet.wms.domain.QWmsBusinessLogEntity;
import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import com.facenet.wms.domain.WmsBusinessLogEntity;
import com.facenet.wms.repository.BusinessLogDetailRepository;
import com.facenet.wms.repository.BusinessLogRepository;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.BusinessLogDTO;
import com.facenet.wms.service.dto.BusinessLogDetailDTO;
import com.facenet.wms.service.dto.QBusinessLogDetailDTO;
import com.facenet.wms.service.dto.response.PageFilterInputV2;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.utils.Utils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.*;

@Service
public class BusinessLogService {
    private final BusinessLogRepository businessLogRepository;
    private final BusinessLogDetailRepository businessLogDetailRepository;

    @Value("${spring.jpa.properties.hibernate.jdbc.batch_size}")
    private int batchSize;

    private final EntityManager entityManager;

    public BusinessLogService(
        BusinessLogRepository businessLogRepository,
        BusinessLogDetailRepository businessLogDetailRepository,
        EntityManager entityManager
    ) {
        this.businessLogRepository = businessLogRepository;
        this.businessLogDetailRepository = businessLogDetailRepository;
        this.entityManager = entityManager;
    }

    public Page<WmsBusinessLogEntity> getAllChangeLog(PageFilterInputV2<BusinessLogDTO> filter) {
        return getAllLog(filter, Utils.getPageable(filter.getPageNumber(), filter.getPageSize()));
    }

    public Page<WmsBusinessLogEntity> getAllLog(PageFilterInputV2<BusinessLogDTO> input, Pageable pageable) {
        QWmsBusinessLogEntity qBusinessLogEntity = QWmsBusinessLogEntity.wmsBusinessLogEntity;
        JPAQuery<WmsBusinessLogEntity> query = new JPAQueryFactory(entityManager).selectFrom(qBusinessLogEntity);
        String common;
        if(input.getCommon() != null){
            common = input.getCommon().trim();
        }else {
            common = input.getCommon();
        }
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (!StringUtils.isEmpty(input.getFilter().getUserName())) {
            booleanBuilder.and(qBusinessLogEntity.userName.containsIgnoreCase(input.getFilter().getUserName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getActionName())) {
            booleanBuilder.and(qBusinessLogEntity.actionName.containsIgnoreCase(input.getFilter().getActionName().trim()));
        }
        if (!StringUtils.isEmpty(input.getFilter().getFunctionName())) {
            booleanBuilder.and(qBusinessLogEntity.functionName.containsIgnoreCase(input.getFilter().getFunctionName().trim()));
        }
//        if (input.getFilter().getStartCreatedAt() != null && input.getFilter().getEndCreatedAt() != null) {
//            booleanBuilder.and(qBusinessLogEntity.createdAt.goe(input.getFilter().getStartCreatedAt()));
//            booleanBuilder.and(qBusinessLogEntity.createdAt.loe(input.getFilter().getEndCreatedAt()));
//        }
        if (!StringUtils.isEmpty(common)) {
            booleanBuilder.and(
                qBusinessLogEntity.userName
                    .containsIgnoreCase(common)
                    .or(qBusinessLogEntity.actionName.containsIgnoreCase(common))
                    .or(qBusinessLogEntity.functionName.containsIgnoreCase(common))
            );
        }
        query.where(booleanBuilder);
        if (!StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qBusinessLogEntity, input.getSortProperty());
            query.orderBy(new OrderSpecifier(input.getSortOrder(), fieldPath));
        }
        return new PageImpl<>(query.fetch(), pageable, query.fetchCount());
    }

    public Page<BusinessLogDetailDTO> getChangeLogDetail(Long id, PageFilterInputV2<BusinessLogDetailDTO> filter) {
        WmsBusinessLogEntity businessLog = businessLogRepository.findById(id).orElse(null);
        if (businessLog == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        return getAllByBusinessLogEntity(
            businessLog,
            filter,
            Utils.getPageable(filter.getPageNumber(), filter.getPageSize())
        );
    }

    public Page<BusinessLogDetailDTO> getAllByBusinessLogEntity(
        WmsBusinessLogEntity businessLogEntity,
        PageFilterInputV2<BusinessLogDetailDTO> filter,
        Pageable pageable
    ) {
        QWmsBusinessDetailLogEntity qBusinessLogDetailEntity = QWmsBusinessDetailLogEntity.wmsBusinessDetailLogEntity;
        JPAQuery<BusinessLogDetailDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QBusinessLogDetailDTO(
                    qBusinessLogDetailEntity.fieldName,
                    qBusinessLogDetailEntity.lastValue,
                    qBusinessLogDetailEntity.newValue
                )
            )
            .from(qBusinessLogDetailEntity);
        if (pageable.isPaged()) {
            query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qBusinessLogDetailEntity.businessLogId.eq(businessLogEntity));
        if (!StringUtils.isEmpty(filter.getFilter().getKeyTitle())) {
            booleanBuilder.and(qBusinessLogDetailEntity.fieldName.containsIgnoreCase(filter.getFilter().getKeyTitle()));
        }
        if (!StringUtils.isEmpty(filter.getFilter().getLastValue())) {
            booleanBuilder.and(qBusinessLogDetailEntity.lastValue.containsIgnoreCase(filter.getFilter().getLastValue()));
        }
        if (!StringUtils.isEmpty(filter.getFilter().getNewValue())) {
            booleanBuilder.and(qBusinessLogDetailEntity.newValue.containsIgnoreCase(filter.getFilter().getNewValue()));
        }
        query.where(booleanBuilder);

        if (!StringUtils.isEmpty(filter.getSortProperty())) {
            switch (filter.getSortProperty()) {
                case "newValue":
                    query.orderBy(new OrderSpecifier<>(filter.getSortOrder(), qBusinessLogDetailEntity.newValue));
                    break;
                case "lastValue":
                    query.orderBy(new OrderSpecifier<>(filter.getSortOrder(), qBusinessLogDetailEntity.lastValue));
                    break;
                case "fieldName":
                    query.orderBy(new OrderSpecifier<>(filter.getSortOrder(), qBusinessLogDetailEntity.fieldName));
                    break;
            }
        }
        return new PageImpl<>(query.fetch(), pageable, query.fetchCount());
    }

    public Set<String> getCommonAutocomplete(PageFilterInputV2<BusinessLogDTO> input) {
        Page<WmsBusinessLogEntity> data = getAllChangeLog(input);
        String query = input.getCommon().toLowerCase();
        Set<String> result = new HashSet<>();
        for (WmsBusinessLogEntity businessLogEntity : data.getContent()) {
            if (businessLogEntity.getActionName().toLowerCase().contains(query)) result.add(businessLogEntity.getActionName());
            if (businessLogEntity.getUserName().toLowerCase().contains(query)) result.add(businessLogEntity.getUserName());
            if (businessLogEntity.getFunctionName().toLowerCase().contains(query)) result.add(businessLogEntity.getFunctionName());
        }
        return result;
    }

    public void insertInsertionLog(String fuctionName, List<WmsBusinessDetailLogEntity> newValue) {
        WmsBusinessLogEntity savedBusinessLogEntity = businessLogRepository.save(getBusinessLog(fuctionName, "INSERT"));

        List<WmsBusinessDetailLogEntity> entities = new ArrayList<>();
        int cnt = 0;
        for(WmsBusinessDetailLogEntity entity : newValue){
            cnt++;
            entity.setBusinessLogId(savedBusinessLogEntity);
            entities.add(entity);
            if(cnt == batchSize){
                businessLogDetailRepository.saveAllAndFlush(entities);
                entities.clear();
                cnt = 0;
            }
        }
        if(!entities.isEmpty()){
            businessLogDetailRepository.saveAll(entities);
        }
    }

//    public void insertInsertionLogByBatch(int entityType, Map<Integer, List<BusinessLogDetailEntity>> newValue) {
//        List<BusinessLogEntity> businessLogEntities = new ArrayList<>(newValue.size());
//        newValue.forEach((key, value) -> {
//            BusinessLogEntity businessLogEntity = getBusinessLog(key, entityType, "INSERT");
//            businessLogEntity.setBusinessLogDetails(value);
//            value.forEach(businessLogDetailEntity -> businessLogDetailEntity.setBusinessLog(businessLogEntity));
//            businessLogEntities.add(businessLogEntity);
//        });
//        businessLogRepository.saveAll(businessLogEntities);
//    }


    public WmsBusinessLogEntity insertUpdateLog(String functionName, List<WmsBusinessDetailLogEntity> value) {
        WmsBusinessLogEntity savedBusinessLogEntity = businessLogRepository.save(getBusinessLog(functionName, "UPDATE"));

        value.forEach(businessLogDetailEntity -> businessLogDetailEntity.setBusinessLogId(savedBusinessLogEntity));
        businessLogDetailRepository.saveAll(value);

        return savedBusinessLogEntity;
    }


//    public void insertUpdateDynamicPropertiesLog(BusinessLogEntity businessLogEntity, List<BusinessLogDetailEntity> newValue) {
//        newValue.forEach(businessLogDetailEntity -> businessLogDetailEntity.setBusinessLog(businessLogEntity));
//        businessLogDetailRepository.saveAll(newValue);
//    }

    public void insertDeleteLog(String functionName, List<WmsBusinessDetailLogEntity> oldValue) {
        WmsBusinessLogEntity savedBusinessLogEntity = businessLogRepository.save(getBusinessLog(functionName, "DELETE"));

        oldValue.forEach(businessLogDetailEntity -> businessLogDetailEntity.setBusinessLogId(savedBusinessLogEntity));
        businessLogDetailRepository.saveAll(oldValue);
    }

    private WmsBusinessLogEntity getBusinessLog(String fuctionName, String actionName) {
        WmsBusinessLogEntity businessLogEntity = new WmsBusinessLogEntity();
        businessLogEntity.setFunctionName(fuctionName);
        businessLogEntity.setActionName(actionName);
        businessLogEntity.setUserName(SecurityUtils.getCurrentUserLogin().get());
        return businessLogEntity;
    }
    public <T> List<WmsBusinessDetailLogEntity> toUpdateLogDetail(T oldValue, T newValue) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : newValue.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            if ("id".equals(field.getName()) || "isActive".equals(field.getName())) continue;
            try {
                Field oldValueField = oldValue.getClass().getDeclaredField(field.getName());
                oldValueField.setAccessible(true);
                if (field.get(newValue) != null) {
                    WmsBusinessDetailLogEntity businessLogDetailEntity = new WmsBusinessDetailLogEntity()
                        .fieldName(field.getName())
                        .newValue(field.get(newValue).toString());
                    if (oldValueField.get(oldValue) != null) {
                        businessLogDetailEntity.lastValue(oldValueField.get(oldValue).toString());
                    }
                    result.add(businessLogDetailEntity);
                }
            } catch (IllegalAccessException | NoSuchFieldException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public <T> List<WmsBusinessDetailLogEntity> toDeletionLogDetail(T entity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(entity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).lastValue(field.get(entity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }
}
