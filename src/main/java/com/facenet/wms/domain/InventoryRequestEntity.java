package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "wms_inventory_request")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryRequestEntity extends AbstractAuditingEntity<Integer> {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "inventory_request_id")
    private Integer id;
    @Basic
    @Column(name = "inventory_request_code")
    private String inventoryRequestCode;
    @Basic
    @Column(name = "warehouse_id")
    private Integer warehouseId; // kho vật lý
    @Basic
    @Column(name = "inventory_type")
    private Integer inventoryType;
    @Basic
    @Column(name = "requester_id")
    private Integer requesterId;
    @Basic
    @Column(name = "request_at")
    private Instant requestAt;
    @Basic
    @Column(name = "refusal_reason")
    private String refusalReason;
    @Basic
    @Column(name = "recall_reason")
    private String recallReason;
    @Basic
    @Column(name = "content")
    private String content;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Column(name = "requester_name")
    private String requesterName;

}
