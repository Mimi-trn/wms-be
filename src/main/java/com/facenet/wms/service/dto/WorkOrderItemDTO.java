package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;

@Data
public class WorkOrderItemDTO {

    private Integer id;
    private String woCode;
    private String itemCode;
    private String itemName;
    private String uom;
    private Double requestQuantity;
    private Double issuedQuantity;
    private Double stockQuantity;

    public WorkOrderItemDTO() {
    }

    @QueryProjection
    public WorkOrderItemDTO(Integer id, String woCode, String itemCode, String itemName, String uom, Double requestQuantity) {
        this.id = id;
        this.woCode = woCode;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.uom = uom;
        this.requestQuantity = requestQuantity;
    }
}
