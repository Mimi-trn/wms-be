package com.facenet.wms.service;

import com.facenet.wms.domain.QWmsGdnAllEntity;
import com.facenet.wms.service.dto.QWmsGdnAllDTO;
import com.facenet.wms.service.dto.WmsGdnAllDTO;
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
public class WmsGdnAllService {

    @Autowired
    private EntityManager entityManager;

    /**
     * Lấy danh sách phiếu xuất kho
     */
    @Transactional
    public ResponseEntity<?> getAllGdn(PageFilterInput<WmsGdnAllDTO> input){
        QWmsGdnAllEntity qWmsGdnAllEntity = QWmsGdnAllEntity.wmsGdnAllEntity;

        WmsGdnAllDTO stringFilter = input.getFilter();
        int pageIndex = input.getPageIndex();
        int pageSize = input.getPageSize();
        BooleanBuilder booleanBuilder = new BooleanBuilder();


        // search common
        if(input.getCommon() != null && !input.getCommon().isBlank()) {
            String key = input.getCommon().toLowerCase();
            booleanBuilder.andAnyOf(
                qWmsGdnAllEntity.exportRequestCode.containsIgnoreCase(key),
                qWmsGdnAllEntity.gdnCode.containsIgnoreCase(key),
                qWmsGdnAllEntity.exportType.stringValue().containsIgnoreCase(key),
                qWmsGdnAllEntity.woCode.containsIgnoreCase(key),
                qWmsGdnAllEntity.status.stringValue().containsIgnoreCase(key),
                qWmsGdnAllEntity.export_status.stringValue().containsIgnoreCase(key)
            );
        }

        // search filter
        if(stringFilter.getExportRequestCode() != null && !input.getFilter().getExportRequestCode().isBlank()){
            booleanBuilder.and(qWmsGdnAllEntity.exportRequestCode.containsIgnoreCase(stringFilter.getExportRequestCode()));
        }
        if(stringFilter.getGdnCode() != null && !input.getFilter().getGdnCode().isBlank()){
            booleanBuilder.and(qWmsGdnAllEntity.gdnCode.containsIgnoreCase(stringFilter.getGdnCode()));
        }
        if(stringFilter.getExportType() != null ){
            booleanBuilder.and(qWmsGdnAllEntity.exportType.stringValue().containsIgnoreCase(stringFilter.getExportType().toString()));
        }
        if(stringFilter.getWoCode() != null && !input.getFilter().getWoCode().isBlank()){
            booleanBuilder.and(qWmsGdnAllEntity.woCode.containsIgnoreCase(stringFilter.getWoCode()));
        }
        if(stringFilter.getStatus() != null){
            booleanBuilder.and(qWmsGdnAllEntity.status.stringValue().containsIgnoreCase(stringFilter.getStatus().toString()));
        }
        if(stringFilter.getExportStatus() != null ){
            booleanBuilder.and(qWmsGdnAllEntity.export_status.stringValue().containsIgnoreCase(stringFilter.getExportStatus().toString()));
        }

        // query
        JPAQuery<WmsGdnAllDTO> query = new JPAQuery<>(entityManager);
        query
            .from(qWmsGdnAllEntity)
            .select(new QWmsGdnAllDTO(
                qWmsGdnAllEntity.exportRequestCode,
                qWmsGdnAllEntity.gdnCode,
                qWmsGdnAllEntity.exportType,
                qWmsGdnAllEntity.woCode,
                qWmsGdnAllEntity.lotId,
                qWmsGdnAllEntity.lotNumber,
                qWmsGdnAllEntity.createdAt,
                qWmsGdnAllEntity.updatedAt,
                qWmsGdnAllEntity.status,
                qWmsGdnAllEntity.export_status
                )
            )
        .where(booleanBuilder);

        // sort
        if (input.getSortProperty() != null && input.getSortOrder() != null) {
            PathBuilder<?> entityPath = new PathBuilder<>(QWmsGdnAllEntity.class, qWmsGdnAllEntity.getMetadata());
            Order order = input.getSortOrder().equalsIgnoreCase("asc") ? Order.ASC : Order.DESC;
            query.orderBy(new OrderSpecifier(order, entityPath.get(input.getSortProperty())));
        }

        // phân trang
        query
            .offset((long) pageIndex * pageSize)
            .limit(pageSize);

        List<WmsGdnAllDTO> result = query.fetch();

        // tổng bản ghi
        long total = new JPAQuery<>(entityManager)
            .from(qWmsGdnAllEntity)
            .where(booleanBuilder)
            .fetchCount();

        Page<WmsGdnAllDTO> page = new PageImpl<>(result, PageRequest.of(pageIndex, pageSize), total);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<WmsGdnAllDTO>>(total).success().data(page.getContent()));
    }
}
