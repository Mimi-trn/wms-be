package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;


@Entity
@Table(name = "wms_inventory_form")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryFormEntity extends AbstractAuditingEntity<Integer> {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "inventory_form_id")
    private Integer id;
    @Basic
    @Column(name = "inventory_form_code")
    private String inventoryFormCode;
    @Basic
    @Column(name = "inventory_request_id")
    private Integer inventoryRequestId;
    @Basic
    @Column(name = "refusal_reason")
    private String refusalReason;
    @Basic
    @Column(name = "is_processed")
    private Boolean isProcessed;
    @Basic
    @Column(name = "conclusion")
    private String conclusion;
    @Basic
    @Column(name = "recall_reason")
    private String recallReason;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "inventory_type")
    private Integer inventoryType;

    @Column(name = "request_at")
    private Instant requestAt;

    @Column(name = "content")
    private String content;

    @Column(name = "warehouse_id")
    private Integer warehouseId;

}
