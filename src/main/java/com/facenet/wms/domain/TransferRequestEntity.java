package com.facenet.wms.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "wms_transfer_request")
@Data
@NoArgsConstructor
public class TransferRequestEntity {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "transfer_request_code")
    private String transferRequestCode;

    @Column(name = "from_warehouse_code")
    private String fromWarehouseCode;

    @Column(name = "to_warehouse_code")
    private String toWarehouseCode;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "sender")
    private String sender;

    @Column(name = "receiver")
    private String receiver;

    @Column(name = "note")
    private String note;

    @Column(name = "wtr_type")
    private Integer wtrType;

    @Column(name = "wtr_type_id")
    private String wtrTypeId; // Mô tả

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "transfer_date")
    private Instant transferDate;

    @Column(name = "receive_date")
    private Instant receiveDate;

    @Column(name = "status")
    private Integer status; // 1 - yêu cầu mới, 2 - đã từ chối, 3 - đã tạo phiếu chuyển kho

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public TransferRequestEntity(
        String fromWarehouseCode,
        String toWarehouseCode,
        Instant transferDate,
        Instant receiveDate,
        String sender,
        String receiver,
        String note,
        String wtrTypeId,
        String transferRequestCode,
        String createdBy,
        Integer status
    ) {
        this.fromWarehouseCode = fromWarehouseCode;
        this.toWarehouseCode = toWarehouseCode;
        this.transferDate = transferDate;
        this.receiveDate = receiveDate;
        this.sender = sender;
        this.receiver = receiver;
        this.note = note;
        this.wtrTypeId = wtrTypeId;
        this.transferRequestCode = transferRequestCode;
        this.createdBy = createdBy;
        this.status = status;
    }
}
