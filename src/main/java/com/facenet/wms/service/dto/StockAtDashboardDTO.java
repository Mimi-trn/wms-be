package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StockAtDashboardDTO {
    private Integer id;

    private String productCode;

    private String itemName;

    private String warehouseCode;

    private String warehouseName;

    private String description;

    private String uom;

    private Double minQuantity;

    private Double remainQuantity;

    private Double holdQuantity;
    private Double actualQuantity;

    private String grnCode;

    private Instant expiredDate;

    private Instant expiredDate2;

    private Integer notificationStatus;
    private String locationCode;
    private String locationDesc;

    @QueryProjection
    public StockAtDashboardDTO(Integer id, String productCode, String itemName, String warehouseCode, String warehouseName, String description, String uom, Double minQuantity, Double remainQuantity, Double holdQuantity, String grnCode, Instant expiredDate, String locationCode, String locationDesc) {
        this.id = id;
        this.productCode = productCode;
        this.itemName = itemName;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.description = description;
        this.uom = uom;
        this.minQuantity = minQuantity;
        this.remainQuantity = remainQuantity;
        this.holdQuantity = holdQuantity;
        this.grnCode = grnCode;
        this.expiredDate = expiredDate;
        this.locationCode = locationCode;
        this.locationDesc = locationDesc;
    }
    @QueryProjection
    public StockAtDashboardDTO(Integer id, String productCode, String itemName, String description, String uom, Double actualQuantity, String grnCode, Instant expiredDate) {
        this.id = id;
        this.productCode = productCode;
        this.itemName = itemName;
        this.description = description;
        this.uom = uom;
        this.remainQuantity = actualQuantity;
        this.grnCode = grnCode;
        this.expiredDate = expiredDate;
    }
}
