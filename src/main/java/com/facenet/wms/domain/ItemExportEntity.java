package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "wms_item_export")
public class ItemExportEntity extends AbstractAuditingEntity<Integer> {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;

    @Basic
    @Column(name = "product_code")
    private String productCode;

    @Basic
    @Column(name = "item_code")
    private String itemCode;

    @Basic
    @Column(name = "item_name")
    private String itemName;

    @Basic
    @Column(name = "item_group_id")
    private Integer itemGroupId;

    @Basic
    @Column(name = "description")
    private String description;

    @Basic
    @Column(name = "uom")
    private String uom;

    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Basic
    @Column(name = "export_request_code")
    private String exportRequestCode;

    @Basic
    @Column(name = "gdn_code")
    private String gdnCode;

    @Basic
    @Column(name = "product_id")
    private Integer productId;

    @Basic
    @Column(name = "material_id")
    private Integer materialId;

    @Basic
    @Column(name = "stock_id")
    private String stockId;

    @Basic
    @Column(name = "wo_code")
    private String woCode;

    @Basic
    @Column(name = "request_quantity")
    private Double requestQuantity;

    @Basic
    @Column(name = "unexported_quantity")
    private Double unexportedQuantity;

    @Basic
    @Column(name = "issued_quantity")
    private Double issuedQuantity;

    @Basic
    @Column(name = "actual_quantity")
    private Double actualQuantity;

    @Basic
    @Column(name = "note")
    private String note;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Basic
    @Column(name = "doc_entry")
    private Integer docEntry;

    @Column(name = "export_date")
    private Instant exportDate;
}
