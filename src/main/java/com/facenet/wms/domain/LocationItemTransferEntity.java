package com.facenet.wms.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Data;

@Entity
@Data
@Table(name = "wms_location_item_transfer")
public class LocationItemTransferEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "transfer_item_id")
    private Integer transferItemId;

    @Column(name = "wtr_code")
    private String wtrCode; // Mã phiếu chuyển kho

    @Column(name = "transfer_request_code")
    private String transferRequestCode; // Mã ycck kho

    @Column(name = "from_warehouse_code")
    private String fromWarehouseCode;

    @Column(name = "from_location_code")
    private String fromLocationCode;

    @Column(name = "from_location_name")
    private String fromLocationName;

    @Column(name = "item_quantity")
    private Double itemQuantity; // Số lượng hàng mỗi kiện

    @Column(name = "package_quantity")
    private Integer packageQuantity; // Số lượng kiện tại vị trí

    @Column(name = "to_warehouse_code")
    private String toWarehouseCode; // Mã kho đích

    @Column(name = "to_location_code")
    private String toLocationCode;

    @Column(name = "to_location_name")
    private String toLocationName;

    @Column(name = "actual_quantity")
    private Double actualQuantity; // Số lượng thực tế chuyển đi = itemQuantity * packageQuantity
}
