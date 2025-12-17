package com.facenet.wms.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Data;

@Entity
@Table(name = "wms_item_transfer")
@Data
public class ItemTransferEntity {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "transfer_request_code")
    private String transferRequestCode;

    @Column(name = "wtr_code")
    private String wtrCode; // Mã chuyển hàng

    @Column(name = "item_code")
    private String itemCode; // Mã hàng hóa

    @Column(name = "item_name")
    private String itemName; // Tên hàng hóa

    @Column(name = "from_warehouse_code")
    private String fromWarehouseCode; // Mã kho xuất

    @Column(name = "to_warehouse_code")
    private String toWarehouseCode; // Mã kho nhập

    @Column(name = "uom")
    private String uom; // Đơn vị tính

    @Column(name = "request_quantity")
    private Double requestQuantity; // Số lượng yêu cầu chuyển

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "doc_entry")
    private Integer docEntry;

    @Column(name = "line_num")
    private Integer lineNum;

    @Column(name = "openQuantity")
    private Double openQuantity;

    @Column(name = "transfered_quantity")
    private Double transferedQuantity;

    @Column(name = "stock_quantity")
    private Double stockQuantity;

    @Column(name = "actual_quantity")
    private Double actualQuantity;
}
