package com.facenet.wms.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Data;

@Entity
@Data
@Table(name = "wms_stock_report")
public class StockReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "in_quantity")
    private Double inQuantity;

    @Column(name = "out_quantity")
    private Double outQuantity;

    @Column(name = "doc_date")
    private Instant docDate;

    @Column(name = "item_group_id")
    private Integer itemGroupId;

    @Column(name = "item_group_name")
    private String itemGroupName;

    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Column(name = "warehouse_name")
    private String warehouseName;

    @Column(name = "sap_id")
    private Integer sapId;
}
