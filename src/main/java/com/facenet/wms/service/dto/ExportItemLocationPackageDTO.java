package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ExportItemLocationPackageDTO {

    private Integer id;
    private Integer exportItemId;
    private Integer locationPackageId;
    private Integer packageId;
    private String gdnCode;
    private String grnCode;
    private String productCode;
    private String productName;
    private String itemCode; //Mã hàng hóa
    private String itemName; //Tên hàng hóa
    private String itemDescription; //Mô tả hàng hóa
    private String uom;
    private String warehouseCode; //Mã kho
    private String locationWarehouseName; //Tên kho
    private String locationCode; //Mã vị trí
    private String locationName; //Vị trí
    private Double itemQuantity; //Số lượng hàng mỗi kiện
    private Integer packageQuantity; //Số lượng kiện tại vị trí
    private Integer exportPackageQuantity; //Số lượng kiện xuất
    private Integer pickupQuantity;
    private Double exportItemQuantity; //Số lượng hàng xuất
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
    private Double requestQuantity;
    private Double actualQuantity;
    private Double openQuantity;
    private Double unexportedQuantity;
    private Double issuedQuantity;
    private List<LocationExportItemDTO> locationList = new ArrayList<>();

    @QueryProjection
    public ExportItemLocationPackageDTO(
        Integer id,
        Integer exportItemId,
        Integer locationPackageId,
        String gdnCode,
        String grnCode,
        String productCode,
        String productName,
        String itemName,
        String itemDescription,
        String locationWarehouseName,
        String locationCode,
        String locationName,
        Double itemQuantity,
        Integer packageQuantity,
        Integer exportPackageQuantity,
        Double exportItemQuantity,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy
    ) {
        this.id = id;
        this.exportItemId = exportItemId;
        this.locationPackageId = locationPackageId;
        this.gdnCode = gdnCode;
        this.grnCode = grnCode;
        this.productCode = productCode;
        this.productName = productName;
        this.itemName = itemName;
        this.itemDescription = itemDescription;
        this.locationWarehouseName = locationWarehouseName;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.itemQuantity = itemQuantity;
        this.packageQuantity = packageQuantity;
        this.exportPackageQuantity = exportPackageQuantity;
        this.exportItemQuantity = exportItemQuantity;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }

    @QueryProjection
    public ExportItemLocationPackageDTO(
        Integer id,
        Integer exportItemId,
        Integer locationPackageId,
        Integer packageId,
        String gdnCode,
        String grnCode,
        String productCode,
        String productName,
        String itemName,
        String itemDescription,
        String uom,
        String locationWarehouseName,
        String locationCode,
        String locationName,
        Double itemQuantity,
        Integer packageQuantity,
        Integer exportPackageQuantity,
        Integer pickupQuantity,
        Double exportItemQuantity,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy
    ) {
        this.id = id;
        this.exportItemId = exportItemId;
        this.locationPackageId = locationPackageId;
        this.packageId = packageId;
        this.gdnCode = gdnCode;
        this.grnCode = grnCode;
        this.productCode = productCode;
        this.productName = productName;
        this.itemName = itemName;
        this.itemDescription = itemDescription;
        this.uom = uom;
        this.locationWarehouseName = locationWarehouseName;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.itemQuantity = itemQuantity;
        this.packageQuantity = packageQuantity;
        this.exportPackageQuantity = exportPackageQuantity;
        this.pickupQuantity = pickupQuantity;
        this.exportItemQuantity = exportItemQuantity;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }
}
