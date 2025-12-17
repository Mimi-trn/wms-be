package com.facenet.wms.repository.custom.impl;

import com.facenet.wms.domain.QEmployeeEntity;
import com.facenet.wms.domain.QTeamGroupEntity;
import com.facenet.wms.repository.custom.EmployeeCustomRepository;
import com.facenet.wms.service.dto.EmployeeDTO;
import com.facenet.wms.service.dto.QEmployeeDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import liquibase.util.StringUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
public class EmployeeCustomImpl implements EmployeeCustomRepository {
    @PersistenceContext
    EntityManager entityManager;

    @Override
    public Page<EmployeeDTO> getAllEmployee(PageFilterInput<EmployeeDTO> employeeInput, Pageable pageable) {
        EmployeeDTO employeeFilter = employeeInput.getFilter();
        QEmployeeEntity qEmployeeEntity = QEmployeeEntity.employeeEntity;
        JPAQuery<EmployeeDTO> query = new JPAQueryFactory(entityManager)
            .select(new QEmployeeDTO(
                qEmployeeEntity.id,
                qEmployeeEntity.employeeCode,
                qEmployeeEntity.employeeName,
                qEmployeeEntity.employeePhone,
                qEmployeeEntity.employeeEmail,
                qEmployeeEntity.employeeNote,
                qEmployeeEntity.employeeStatus,
                qEmployeeEntity.employeeAddress,
                qEmployeeEntity.employeePosition
            ))
            .from(qEmployeeEntity);
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qEmployeeEntity.isActive.isTrue());
        if (!StringUtil.isEmpty(employeeFilter.getEmployeeCode())) {
            booleanBuilder.and(qEmployeeEntity.employeeCode.containsIgnoreCase(employeeFilter.getEmployeeCode()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getEmployeeName())) {
            booleanBuilder.and(qEmployeeEntity.employeeName.containsIgnoreCase(employeeFilter.getEmployeeName()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getEmployeePhone())) {
            booleanBuilder.and(qEmployeeEntity.employeePhone.containsIgnoreCase(employeeFilter.getEmployeePhone()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getEmployeeEmail())) {
            booleanBuilder.and(qEmployeeEntity.employeeEmail.containsIgnoreCase(employeeFilter.getEmployeeEmail()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getEmployeeNote())) {
            booleanBuilder.and(qEmployeeEntity.employeeNote.containsIgnoreCase(employeeFilter.getEmployeeNote()));
        }
        if (employeeFilter.getEmployeeStatus() != null) {
            booleanBuilder.and(qEmployeeEntity.employeeStatus.eq(employeeFilter.getEmployeeStatus()));
        }
        if (employeeFilter.getEmployeePosition() != null) {
            booleanBuilder.and(qEmployeeEntity.employeePosition.eq(employeeFilter.getEmployeePosition()));
        }
        if (!StringUtils.isEmpty(employeeInput.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qEmployeeEntity, employeeInput.getSortProperty());

            if (employeeInput.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<EmployeeDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }

    @Override
    public Page<EmployeeDTO> getAllEmployeeV2(PageFilterInput2<EmployeeDTO> employeeInput, Pageable pageable) {
        EmployeeDTO employeeFilter = employeeInput.getFilter();
        QEmployeeEntity qEmployeeEntity = QEmployeeEntity.employeeEntity;
        QTeamGroupEntity qTeamGroupEntity = QTeamGroupEntity.teamGroupEntity;
        JPAQuery<EmployeeDTO> query = new JPAQueryFactory(entityManager)
            .select(new QEmployeeDTO(
                qEmployeeEntity.id,
                qEmployeeEntity.employeeCode,
                qEmployeeEntity.employeeName,
                qTeamGroupEntity.teamGroupName,
                qTeamGroupEntity.teamGroupId,
                qTeamGroupEntity.teamGroupCode,
                qEmployeeEntity.employeePhone,
                qEmployeeEntity.employeeEmail,
                qEmployeeEntity.employeeStatus
            ))
            .from(qEmployeeEntity)
            .innerJoin(qTeamGroupEntity).on(qEmployeeEntity.teamGroupId.eq(qTeamGroupEntity.teamGroupId));
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qEmployeeEntity.isActive.isTrue());
        booleanBuilder.and(qTeamGroupEntity.isActive.isTrue());
        if (!StringUtil.isEmpty(employeeFilter.getReceiverCode())) {
            booleanBuilder.and(qEmployeeEntity.employeeCode.containsIgnoreCase(employeeFilter.getReceiverCode()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getReceiverName())) {
            booleanBuilder.and(qEmployeeEntity.employeeName.containsIgnoreCase(employeeFilter.getReceiverName()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getTeamGroup())) {
            booleanBuilder.and(qTeamGroupEntity.teamGroupName.containsIgnoreCase(employeeFilter.getTeamGroup()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getEmployeePhone())) {
            booleanBuilder.and(qEmployeeEntity.employeePhone.containsIgnoreCase(employeeFilter.getEmployeePhone()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getEmployeeEmail())) {
            booleanBuilder.and(qEmployeeEntity.employeeEmail.containsIgnoreCase(employeeFilter.getEmployeeEmail()));
        }
        if (!StringUtil.isEmpty(employeeFilter.getEmployeeNote())) {
            booleanBuilder.and(qEmployeeEntity.employeeNote.containsIgnoreCase(employeeFilter.getEmployeeNote()));
        }
        if (employeeFilter.getEmployeeStatus() != null) {
            booleanBuilder.and(qEmployeeEntity.employeeStatus.eq(employeeFilter.getEmployeeStatus()));
        }
        if (!StringUtils.isEmpty(employeeInput.getSortProperty())) {
            Path<Object> fieldPath;
            if (
                employeeInput.getSortProperty().equals("teamGroup")
            ) {
                fieldPath = Expressions.path(Object.class, qTeamGroupEntity, "teamGroupName");
            } else {
                fieldPath = Expressions.path(Object.class, qEmployeeEntity, employeeInput.getSortProperty());
            }
            if (employeeInput.getSortOrder().equals("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }
        query.where(booleanBuilder);
        List<EmployeeDTO> result = query.fetch();
        return new PageImpl<>(result, pageable, query.fetchCount());
    }
}
