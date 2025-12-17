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
@Table(name = "wms_gdn")
public class GdnEntity extends AbstractAuditingEntity<Integer>{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "gdn_code")
    private String gdnCode;
    @Basic
    @Column(name = "export_request_code")
    private String exportRequestCode;
    @Basic
    @Column(name = "export_type")
    private Integer exportType;
    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;
    @Basic
    @Column(name = "wo_code")
    private String woCode;
    @Basic
    @Column(name = "receiver_name")
    private String receiverName;
    @Basic
    @Column(name = "receiver_code")
    private String receiverCode;
    @Basic
    @Column(name = "note")
    private String note;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "approver_name")
    private String approverName;
    @Basic
    @Column(name = "approver_code")
    private String approverCode;
    @Basic
    @Column(name = "shipper_name")
    private String shipperName;
    @Basic
    @Column(name = "shipper_code")
    private String shipperCode;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Basic
    @Column(name = "inventory_form_code")
    private String inventoryFormCode;
    @Basic
    @Column(name = "delivery_at")
    private Instant deliveryAt;
    @Basic
    @Column(name = "export_status")
    private Integer exportStatus;
    @Basic
    @Column(name = "export_at")
    private Instant exportAt;

    @Basic
    @Column(name = "so_code")
    private String soCode;

    @Basic
    @Column(name = "product_code")
    private String productCode;

    @Basic
    @Column(name = "product_name")
    private String productName;

    @Basic
    @Column(name = "customer_name")
    private String customerName;

    @Basic
    @Column(name = "product_type")
    private String productType;

    @Basic
    @Column(name = "doc_entry")
    private Integer docEntry;

    @Basic
    @Column(name = "export_type_id")
    private String exportTypeId;

    @Basic
    @Column(name = "lot_id")
    private String lotId;

    @Basic
    @Column(name = "lot_number")
    private Integer lotNumber;

    @Basic
    @Column(name = "start_at")
    private Instant startAt;

    @Basic
    @Column(name = "end_at")
    private Instant endAt;

    @Basic
    @Column(name = "bpl_name")
    private String bplName;

    @Basic
    @Column(name = "post_date")
    private Instant postDate;

    @Basic
    @Column(name = "doc_date")
    private Instant docDate;
}
