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
@Table(name = "wms_export_request")
public class ExportRequestEntity extends AbstractAuditingEntity<Integer>{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "export_request_id")
    private Integer exportRequestId;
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
    @Column(name = "product_code")
    private String productCode;
    @Basic
    @Column(name = "product_name")
    private String productName;
    @Basic
    @Column(name = "quantity")
    private Double quantity;
    @Basic
    @Column(name = "start_at")
    private Instant startAt;
    @Basic
    @Column(name = "end_at")
    private Instant endAt;
    @Basic
    @Column(name = "so_code")
    private String soCode;
    @Basic
    @Column(name = "customer_code")
    private String customerCode;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "note")
    private String note;
    @Basic
    @Column(name = "lot_id")
    private String lotId;
    @Basic
    @Column(name = "lot_number")
    private Integer lotNumber;
    @Basic
    @Column(name = "receiver_code")
    private String receiverCode;
    @Basic
    @Column(name = "receiver_name")
    private String receiverName;

    @Column(name = "customer_name")
    private String customerName;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Basic
    @Column(name = "export_type_id")
    private String exportTypeId;

    @Override
    public Integer getId() {
        return this.exportRequestId;
    }
}
