package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QEmailConfigurationEmployeeEntity;
import com.facenet.wms.domain.QEmailConfigurationEntity;
import com.facenet.wms.domain.QEmailConfigurationTeamGroupEntity;
import com.facenet.wms.repository.custom.EmailConfigurationCustomRepository;
import com.facenet.wms.service.dto.EmailConfigurationDTO;
import com.facenet.wms.service.dto.QEmailConfigurationDTO;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EmailConfigurationCustomRepositoryImpl implements EmailConfigurationCustomRepository {
    @PersistenceContext
    EntityManager entityManager;

    @Override
    public Page<EmailConfigurationDTO> getAll(PageFilterInput<EmailConfigurationDTO> input, Pageable pageable) {
        QEmailConfigurationEntity qEmailConfigurationEntity = QEmailConfigurationEntity.emailConfigurationEntity;
        QEmailConfigurationEmployeeEntity qEmailConfigurationEmployeeEntity = QEmailConfigurationEmployeeEntity.emailConfigurationEmployeeEntity;
        QEmailConfigurationTeamGroupEntity qEmailConfigurationTeamGroupEntity = QEmailConfigurationTeamGroupEntity.emailConfigurationTeamGroupEntity;
        EmailConfigurationDTO emailConfigurationDTO = input.getFilter();
        JPAQuery<EmailConfigurationDTO> query = new JPAQueryFactory(entityManager)
            .selectDistinct(
                new QEmailConfigurationDTO(
                    qEmailConfigurationEntity.id,
                    qEmailConfigurationEntity.emailHeader,
                    qEmailConfigurationEntity.emailType,
                    qEmailConfigurationEntity.emailTypeString,
                    qEmailConfigurationEntity.status,
                    qEmailConfigurationEntity.receiverList,
                    qEmailConfigurationEntity.ccList,
                    qEmailConfigurationEntity.receiverGroupList,
                    qEmailConfigurationEntity.ccGroupList
                )
            ).from(qEmailConfigurationEntity)
            .leftJoin(qEmailConfigurationEmployeeEntity).on(qEmailConfigurationEntity.id.eq(qEmailConfigurationEmployeeEntity.emailId))
            .leftJoin(qEmailConfigurationTeamGroupEntity).on(qEmailConfigurationEntity.id.eq(qEmailConfigurationTeamGroupEntity.emailId));
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qEmailConfigurationEntity.isActive.isTrue());
        if (!StringUtils.isEmpty(input.getCommon())) {
            booleanBuilder.and(
                qEmailConfigurationEntity.emailHeader
                    .containsIgnoreCase(input.getCommon())
                    .or(qEmailConfigurationEntity.emailTypeString.containsIgnoreCase(input.getCommon()))
                    .or(qEmailConfigurationEmployeeEntity.email.containsIgnoreCase(input.getCommon()))
                    .or(qEmailConfigurationTeamGroupEntity.teamGroupName.containsIgnoreCase(input.getCommon()))
            );
        }
        if (!StringUtils.isEmpty(emailConfigurationDTO.getEmailHeader())) {
            qEmailConfigurationEntity.emailHeader.containsIgnoreCase(emailConfigurationDTO.getEmailHeader());
        }
        if (!StringUtils.isEmpty(emailConfigurationDTO.getEmailTypeString())) {
            qEmailConfigurationEntity.emailTypeString.containsIgnoreCase(emailConfigurationDTO.getEmailTypeString());
        }
        if (!StringUtils.isEmpty(emailConfigurationDTO.getFilterEmail())) {
            qEmailConfigurationEmployeeEntity.email.containsIgnoreCase(emailConfigurationDTO.getFilterEmail());
        }
        if (!StringUtils.isEmpty(emailConfigurationDTO.getFilterTeamGroup())) {
            qEmailConfigurationTeamGroupEntity.teamGroupName.containsIgnoreCase(emailConfigurationDTO.getFilterTeamGroup());
        }
        if (emailConfigurationDTO.getId() != null) {
            qEmailConfigurationEntity.id.eq(emailConfigurationDTO.getId());
        }
        if (emailConfigurationDTO.getStatus() != null) {
            qEmailConfigurationEntity.status.eq(emailConfigurationDTO.getStatus());
        }
        if (!org.springframework.util.StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qEmailConfigurationEntity, input.getSortProperty());
            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<EmailConfigurationDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
