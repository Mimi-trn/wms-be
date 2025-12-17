package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "location_export_item")
public class LocationExportItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "export_item_id")
    private Integer exportItemId;

    @Column(name = "gdn_code")
    private String gdnCode; // Mã phiếu xuất kho

    @Column(name = "export_request_code")
    private String exportRequestCode; // Mã phiếu xuất kho

    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Column(name = "location_code")
    private String locationCode;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "item_quantity")
    private Double itemQuantity; // Số lượng hàng mỗi kiện

    @Column(name = "package_quantity")
    private Integer packageQuantity; // Số lượng kiện tại vị trí
}
