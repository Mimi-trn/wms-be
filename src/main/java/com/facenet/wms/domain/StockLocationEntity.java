package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "wms_stock_location")
public class StockLocationEntity {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;

    @Basic
    @Column(name = "item_code")
    private String itemCode;

    @Basic
    @Column(name = "item_name")
    private String itemName;

    @Basic
    @Column(name = "item_group")
    private String itemGroup;

    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Basic
    @Column(name = "warehouse_name")
    private String warehouseName;

    @Basic
    @Column(name = "description")
    private String description;

    @Basic
    @Column(name = "uom")
    private String uom;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "stock_location_quantity")
    private Double stockLocationQuantity;

    @Column(name = "location_code")
    private String locationCode;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "total_stock_quantity")
    private Double totalStockQuantity;
}
