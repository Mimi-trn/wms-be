package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class WorkOrderDTO {

    private Integer id;
    private String woCode;
    private String productCode;
    private String productName;
    private String uom;
    private Instant startDate;
    private Instant endDate;
    private Integer status;
    private List<WorkOrderItemDTO> workOrderItemList;

    public WorkOrderDTO() {
    }

    @QueryProjection
    public WorkOrderDTO(Integer id, String woCode, String productCode, String productName, String uom, Instant startDate, Instant endDate, Integer status) {
        this.id = id;
        this.woCode = woCode;
        this.productCode = productCode;
        this.productName = productName;
        this.uom = uom;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }
}
