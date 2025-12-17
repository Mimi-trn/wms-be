package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PackageDTO {

    private Integer id;
    private Integer itemId;
    private String productCode;
    private String itemName;
    private String description;
    private String uom;
    private String grnCode;
    private Double itemQuantity;
    private Integer packageQuantity; //Số lượng kiện tồn
    private Integer putawayQuantity; //Số lượng kiện đã lưu kho
    private Double totalItem;
    private Double totalPackage; //Tổng hàng hóa = số kiện * số hàng hóa trong kiện. Đang đặt tên nhầm
    private Integer status;
    private Integer importPackageQuantity;
    private String warehouseCode;
    private String locationCode;
    private String locationName;

    //private List<LocationPackageDTO> ListLocationPackage;

    @QueryProjection
    public PackageDTO(
        Integer id,
        Integer itemId,
        String productCode,
        String grnCode,
        String itemName,
        String description,
        String uom,
        Double itemQuantity,
        Integer packageQuantity,
        Integer status
    ) {
        this.id = id;
        this.itemId = itemId;
        this.productCode = productCode;
        this.grnCode = grnCode;
        this.itemName = itemName;
        this.description = description;
        this.uom = uom;
        this.itemQuantity = itemQuantity;
        this.packageQuantity = packageQuantity;
        this.status = status;
    }

    public PackageDTO(
        Integer id,
        Integer itemId,
        String productCode,
        String grnCode,
        String itemName,
        String description,
        String uom,
        Double itemQuantity,
        Integer packageQuantity,
        Integer putawayQuantity,
        Integer status
    ) {
        this.id = id;
        this.itemId = itemId;
        this.productCode = productCode;
        this.grnCode = grnCode;
        this.itemName = itemName;
        this.description = description;
        this.uom = uom;
        this.itemQuantity = itemQuantity;
        this.packageQuantity = packageQuantity;
        this.putawayQuantity = putawayQuantity;
        this.status = status;
    }

    //Chi tiết phiếu
    @QueryProjection
    public PackageDTO(
        Integer id,
        Double itemQuantity,
        Integer packageQuantity,
        Integer status,
        Double totalItem,
        String warehouseCode,
        String locationCode,
        String locationName
    ) {
        this.id = id;
        this.itemQuantity = itemQuantity;
        this.packageQuantity = packageQuantity;
        this.status = status;
        this.totalItem = totalItem;
        this.warehouseCode = warehouseCode;
        this.locationCode = locationCode;
        this.locationName = locationName;
    }

    //Yêu cầu lưu kho
    @QueryProjection
    public PackageDTO(
        Integer id,
        String productCode,
        String itemName,
        Double itemQuantity,
        Integer putawayQuantity,
        Integer packageQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.itemName = itemName;
        this.itemQuantity = itemQuantity;
        this.putawayQuantity = putawayQuantity;
        this.packageQuantity = packageQuantity;
    }

    public Boolean isValid() {
        return this.itemQuantity != null && this.packageQuantity != null;
    }
}
