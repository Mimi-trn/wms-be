package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class WmsStockAllDTO {
    private String uid;
    private String itemCode;
    private String itemName;
    private String warehouseCode;
    private String warehouseName;
    private Integer itemGroup;
    private String description;
    private String uom;
    private Double totalQuantity;
    private Double holdQuantity;
    private Double availableQuantity;
    private String source;

    @QueryProjection
    public WmsStockAllDTO(String uid, String itemCode, String itemName, String warehouseCode, String warehouseName, Integer itemGroup, String description, String uom, Double totalQuantity, Double holdQuantity, Double availableQuantity, String source) {
        this.uid = uid;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.itemGroup = itemGroup;
        this.description = description;
        this.uom = uom;
        this.totalQuantity = totalQuantity;
        this.holdQuantity = holdQuantity;
        this.availableQuantity = availableQuantity;
        this.source = source;
    }
}
