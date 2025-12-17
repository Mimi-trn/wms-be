package com.facenet.wms.service;

import com.facenet.wms.domain.QWmsGrnAllEntity;
import com.facenet.wms.service.dto.QWmsGrnAllDTO;
import com.facenet.wms.service.dto.WmsGrnAllDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.PageResponse;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WmsGrnAllService {

    @Autowired
    private EntityManager entityManager;

    /**
     * Lấy danh sách phiếu nhập kho
     */
    @Transactional
    public ResponseEntity<?> getAll(PageFilterInput<WmsGrnAllDTO> input) {
        QWmsGrnAllEntity qWmsGrnAllEntity = QWmsGrnAllEntity.wmsGrnAllEntity;
        int pageIndex = input.getPageIndex();
        int pageSize = input.getPageSize();

        BooleanBuilder booleanBuilder = new BooleanBuilder();

        // search common
        if (input.getCommon() != null) {
            String common = input.getCommon().toLowerCase();
            booleanBuilder
                .or(qWmsGrnAllEntity.grnCode.containsIgnoreCase(common))
                .or(qWmsGrnAllEntity.importRequestCode.containsIgnoreCase(common))
                .or(qWmsGrnAllEntity.warehouseCode.containsIgnoreCase(common))
                .or(qWmsGrnAllEntity.woCode.containsIgnoreCase(common))
                .or(qWmsGrnAllEntity.importType.stringValue().containsIgnoreCase(common))
                .or(qWmsGrnAllEntity.status.stringValue().containsIgnoreCase(common))
                .or(qWmsGrnAllEntity.importStatus.stringValue().containsIgnoreCase(common))
                .or(qWmsGrnAllEntity.woCode.stringValue().containsIgnoreCase(common));
        }

        // search filter
        WmsGrnAllDTO dto = input.getFilter();
        if (dto != null) {
            if (dto.getGrnCode() != null) {
                booleanBuilder.and(qWmsGrnAllEntity.grnCode.containsIgnoreCase(dto.getGrnCode()));
            }
            if (dto.getImportRequestCode() != null) {
                booleanBuilder.and(qWmsGrnAllEntity.importRequestCode.containsIgnoreCase(dto.getImportRequestCode()));
            }
            if (dto.getWarehouseCode() != null) {
                booleanBuilder.and(qWmsGrnAllEntity.warehouseCode.containsIgnoreCase(dto.getWarehouseCode()));
            }
            if (dto.getWoCode() != null) {
                booleanBuilder.and(qWmsGrnAllEntity.woCode.containsIgnoreCase(dto.getWoCode()));
            }
            if (dto.getImportType() != null) {
                booleanBuilder.and(qWmsGrnAllEntity.importType.stringValue().containsIgnoreCase(dto.getImportType().toString()));
            }
            if (dto.getStatus() != null) {
                booleanBuilder.and(qWmsGrnAllEntity.status.stringValue().containsIgnoreCase(dto.getStatus().toString()));
            }
            if (dto.getImportStatus() != null) {
                booleanBuilder.and(qWmsGrnAllEntity.importStatus.stringValue().containsIgnoreCase(dto.getImportStatus().toString()));
            }
        }

        // query
        JPAQuery<WmsGrnAllDTO> query = new JPAQuery<>(entityManager);
        query.from(qWmsGrnAllEntity)
             .select(new QWmsGrnAllDTO(
                 qWmsGrnAllEntity.grnCode,
                 qWmsGrnAllEntity.importRequestCode,
                 qWmsGrnAllEntity.importType,
                 qWmsGrnAllEntity.warehouseCode,
                 qWmsGrnAllEntity.woCode,
                 qWmsGrnAllEntity.status,
                 qWmsGrnAllEntity.createdAt,
                 qWmsGrnAllEntity.updatedAt,
                 qWmsGrnAllEntity.importStatus))
             .where(booleanBuilder);

        // sort
        if (input.getSortProperty() != null && input.getSortOrder() != null) {
            PathBuilder<?> entityPath = new PathBuilder<>(QWmsGrnAllEntity.class, qWmsGrnAllEntity.getMetadata());
            Order order = input.getSortOrder().equalsIgnoreCase("asc") ? Order.ASC : Order.DESC;
            query.orderBy(new OrderSpecifier(order, entityPath.get(input.getSortProperty())));
        }

        // phân trang
        query.offset((long) pageIndex * pageSize)
            .limit(pageSize);
        List<WmsGrnAllDTO> result = query.fetch();

        long total = new JPAQuery<>(entityManager)
            .from(qWmsGrnAllEntity)
            .where(booleanBuilder)
            .fetchCount();

        Page<WmsGrnAllDTO> page = new PageImpl<>(result, PageRequest.of(pageIndex, pageSize), total);

        return ResponseEntity.status(HttpStatus.OK).body(new PageResponse<List<WmsGrnAllDTO>>(total).success().data(page.getContent()));
    }
}
