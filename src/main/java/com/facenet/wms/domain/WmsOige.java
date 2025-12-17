package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "wms_oige")
@Data
public class WmsOige {

    @EmbeddedId
    private WmsOigeId wmsOigeId;

    @Column(name = "gdn_code")
    private String gdnCode;

    @Column(name = "export_request_code")
    private String exportRequestCode;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_code")
    private String customerCode;

    @Column(name = "doc_num")
    private Integer docNum;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "comments")
    private String comments;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "bpl_name")
    private String bplName;

    @Column(name = "wo_code")
    private String woCode;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "whs_code")
    private String whsCode;

    @Column(name = "export_type")
    private Integer exportType;

    @Column(name = "quantity")
    private Double quantity;

    @Column(name = "open_quantity")
    private Double openQuantity;

    @Column(name = "status")
    private Integer status;

    @Column(name = "export_status")
    private Integer exportStatus;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "id")
    private Integer id;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "uom")
    private String uom;

    @Column(name = "unexprorted_quantity")
    private Double unexportedQuantity;

    @Column(name = "start_at")
    private Instant startAt;

    @Column(name = "end_at")
    private Instant endAt;

    @Column(name = "customer_address")
    private String customerAddress;

    @Column(name = "customer_phone")
    private String customerPhone;

    @Column(name = "approver_name")
    private String approverName;

    @Column(name = "approver_code")
    private String approverCode;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "lot_id")
    private String lotId;

    @Column(name = "lot_number")
    private Integer lotNumber;

    @Column(name = "receiver_code")
    private String receiverCode;

    @Column(name = "receiver_name")
    private String receiverName;

    @Column(name = "shiper_code")
    private String shiperCode;

    @Column(name = "shiper_name")
    private String shiperName;

    @Column(name = "delivery_at")
    private Instant deliveryAt;

    @Column(name = "export_at")
    private Instant exportAt;

    @Column(name = "so_code")
    private String soCode;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "planned_quantity")
    private Double plannedQuantity;

    @Column(name = "exported_quantity")
    private Double exportedQuantity;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Embeddable
    public static class WmsOigeId implements Serializable {
        @Column(name = "doc_entry")
        private Integer docEntry;

        @Column(name = "line_num")
        private Integer lineNum;
    }
}
