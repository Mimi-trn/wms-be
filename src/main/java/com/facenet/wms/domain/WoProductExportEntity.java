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
@Table(name = "wms_wo_product_export")
public class WoProductExportEntity extends AbstractAuditingEntity<Integer>{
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
    @Column(name = "quantity")
    private Double quantity;
    @Basic
    @Column(name = "completed_quantity")
    private Double completedQuantity;
    @Basic
    @Column(name = "import_quantity")
    private Double importQuantity;
    @Basic
    @Column(name = "export_quantity")
    private Double exportQuantity;
    @Basic
    @Column(name = "is_export")
    private Boolean isExport = false;
    @Basic
    @Column(name = "start_at")
    private Instant startAt;
    @Basic
    @Column(name = "end_at")
    private Instant endAt;
    @Basic
    @Column(name = "delivery_at")
    private Instant deliveryAt;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
}
