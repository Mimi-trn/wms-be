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
@Table(name = "wms_wo_material_export")
public class WoMaterialExportEntity extends AbstractAuditingEntity<Integer>{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "product_code")
    private String productCode;
    @Basic
    @Column(name = "wo_code")
    private String woCode;
    @Basic
    @Column(name = "so_code")
    private String soCode;
    @Basic
    @Column(name = "item_name")
    private String itemName;
    @Basic
    @Column(name = "description")
    private String description;
    @Basic
    @Column(name = "item_group")
    private Integer itemGroup;
    @Basic
    @Column(name = "uom")
    private String uom;
    @Basic
    @Column(name = "unexported_quantity")
    private Double unexportedQuantity;
    @Basic
    @Column(name = "quantity")
    private Double quantity;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;
}
