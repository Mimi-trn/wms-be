package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationPackageDTO {
    private Integer id;
    private Integer packageId;
    private String grnCode;//Số CT nhập
    private String productCode;// mã hàng hóa
    private String productName;// tên hàng hóa
    private String locationWarehouseCode;//mã kho
    private String locationWarehouseName;//tên kho
    private String itemType;// nhóm hàng hóa
    private String uom;//đơn vị tính
    private Instant importDate;// ngày nhập
    private Instant importDate2;
    private Instant expiredDate;// ngày hết hạn
    private Instant expiredDate2;
    private Double quantity;// sl hàng tại vị trí
    private Integer packageQuantity;// sl kiện hàng
    private Double itemQuantity;//sl hàng mỗi kiện
    private Integer packageHoldQuantity = 0;//sl đang giữ
    private Integer locationId;
    private String locationCode;//mã vị trí
    private String locationName;
    private String locationDesc;//vị trí
    private String warehouseCode;
    private String warehouseName;
    private String partNumber;
    private Integer putawayQuantity;
    private Integer importPackageQuantity;
    private Integer availablePackageQuantity;
    private Integer packageQuantityForExport;


    @QueryProjection
    public LocationPackageDTO(Integer id, Integer packageId, String grnCode, String productCode, String productName, String locationWarehouseCode, String locationWarehouseName, String itemType, String uom, Instant importDate, Instant expiredDate, Double quantity, Integer packageQuantity, Double itemQuantity, Integer packageHoldQuantity, Integer locationId, String locationCode, String locationName, String locationDesc, String partNumber) {
        this.id = id;
        this.packageId = packageId;
        this.grnCode = grnCode;
        this.productCode = productCode;
        this.productName = productName;
        this.locationWarehouseCode = locationWarehouseCode;
        this.locationWarehouseName = locationWarehouseName;
        this.itemType = itemType;
        this.uom = uom;
        this.importDate = importDate;
        this.expiredDate = expiredDate;
        this.quantity = quantity;
        this.packageQuantity = packageQuantity;
        this.itemQuantity = itemQuantity;
        this.packageHoldQuantity = packageHoldQuantity;
        this.locationId = locationId;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.locationDesc = locationDesc;
        this.partNumber = partNumber;
    }
    @QueryProjection
    public LocationPackageDTO(Integer id, Integer packageId, String grnCode, String productCode, String productName, String locationWarehouseCode, String locationWarehouseName, String itemType, String uom, Instant importDate, Instant expiredDate, Double quantity, Integer packageQuantity, Double itemQuantity, Integer packageHoldQuantity, Integer locationId, String locationCode, String locationName, String locationDesc, String partNumber, String warehouseCode, String warehouseName) {
        this.id = id;
        this.packageId = packageId;
        this.grnCode = grnCode;
        this.productCode = productCode;
        this.productName = productName;
        this.locationWarehouseCode = locationWarehouseCode;
        this.locationWarehouseName = locationWarehouseName;
        this.itemType = itemType;
        this.uom = uom;
        this.importDate = importDate;
        this.expiredDate = expiredDate;
        this.quantity = quantity;
        this.packageQuantity = packageQuantity;
        this.itemQuantity = itemQuantity;
        this.packageHoldQuantity = packageHoldQuantity;
        this.locationId = locationId;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.locationDesc = locationDesc;
        this.partNumber = partNumber;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
    }

    @QueryProjection
    public LocationPackageDTO(
        Integer id,
        String locationWarehouseCode,
        String locationWarehouseName,
        Integer locationId,
        String locationCode,
        String locationName,
        Integer packageQuantity
    ) {
        this.id = id;
        this.locationWarehouseCode = locationWarehouseCode;
        this.locationWarehouseName = locationWarehouseName;
        this.locationId = locationId;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.packageQuantity = packageQuantity;
    }

    // location SAP
    @QueryProjection
    public LocationPackageDTO(
        String locationWarehouseCode,
        String locationWarehouseName,
        Integer packageQuantity
    ) {
        this.locationWarehouseCode = locationWarehouseCode;
        this.locationWarehouseName = locationWarehouseName;
        this.packageQuantity = packageQuantity;
    }

    public Boolean isValid() {
        return this.locationId != null
            && this.packageId != null
            && this.packageQuantity != null;
    }

    @QueryProjection
    public LocationPackageDTO(Integer id, Integer locationId, Integer packageId, Integer packageQuantity, Integer availablePackageQuantity, Double itemQuantity, Double quantity) {
        this.id = id;
        this.locationId = locationId;
        this.packageId = packageId;
        this.packageQuantity = packageQuantity;
        this.availablePackageQuantity = availablePackageQuantity;
        this.itemQuantity = itemQuantity;
        this.quantity = quantity;
    }
}

