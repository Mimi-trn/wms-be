package com.facenet.wms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "wms_stock_all")
@Data
public class WmsStockAllEntity {
    @Id
    private String uid;
    private String itemCode;
    private String itemName;
    private Long warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private Integer itemGroup;
    private String description;
    private String uom;
    private Double totalQuantity;
    private Double holdQuantity;
    private Double availableQuantity;
    private String source;
}
