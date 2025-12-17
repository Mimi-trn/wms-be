package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "wms_export_item_v2", schema = "master_data_management_mkv", catalog = "")
public class ExportItemV2Entity extends AbstractAuditingEntity<Integer>{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "export_request_code")
    private String exportRequestCode;
    @Basic
    @Column(name = "request_quantity")
    private Double requestQuantity;
    @Basic
    @Column(name = "description")
    private String description;
    @Basic
    @Column(name = "item_group")
    private Integer itemGroup;
    @Basic
    @Column(name = "item_name")
    private String itemName;
    @Basic
    @Column(name = "note")
    private String note;
    @Basic
    @Column(name = "product_code")
    private String productCode;
    @Basic
    @Column(name = "uom")
    private String uom;
    @Basic
    @Column(name = "unexported_quantity")
    private Double unexportedQuantity;
    @Basic
    @Column(name = "wo_code")
    private String woCode;
    @Basic
    @Column(name = "stock_id")
    private Integer stockId;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive;
}
