package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemExportDTO {

    private Integer id;
    private String exportRequestCode;
    private String productCode; //Mã hàng hóa
    private String itemName; //Tên hàng hóa
    private String productName; //Cũng là tên hàng hóa
    private String uom; //Đơn vị tính
    private Integer itemGroupId;
    private String description; //Mô tả
    private Double requestQuantity; //Số lượng yêu cầu
    private Double unexportedQuantity;
    private Double exportQuantity; //Số lượng thực xuất
    private String woCode;
    private String soCode;
    private String note; //ghi chú
    private String stockId;
    private Instant createdAt;
    private Instant createdAt2;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
    private Integer productId;
    private Integer materialId;
    private Double remainQuantity;
    private Double quantity;
    private String gdnCode;
    private Instant exportAt;
    private Instant exportAt2;
    private String warehouseCode;
    private String warehouseName;
    private Integer exportType;
    private String itemCode;
    private Double issuedQuantity;
    private Double actualQuantity;
    private List<ExportItemLocationPackageDTO> exportPackageList = new ArrayList<>();
    private List<LocationExportItemDTO> locationList = new ArrayList<>();

    // getAllItemByGdnCodeV2
    @QueryProjection
    public ItemExportDTO(
        Integer id,
        String exportRequestCode,
        Double requestQuantity,
        Double actualQuantity,
        String description,
        Integer itemGroupId,
        String productName,
        String itemName,
        String note,
        String productCode,
        String uom,
        Double unexportedQuantity,
        String warehouseCode,
        Double issuedQuantity,
        String itemCode
    ) {
        this.id = id;
        this.exportRequestCode = exportRequestCode;
        this.requestQuantity = requestQuantity;
        this.actualQuantity = actualQuantity;
        this.description = description;
        this.itemGroupId = itemGroupId;
        this.productName = productName;
        this.itemName = itemName;
        this.note = note;
        this.productCode = productCode;
        this.uom = uom;
        this.unexportedQuantity = unexportedQuantity;
        this.warehouseCode = warehouseCode;
        this.issuedQuantity = issuedQuantity;
        this.itemCode = itemCode;
    }

    //product
    @QueryProjection
    public ItemExportDTO(
        Integer id,
        String productCode,
        String woCode,
        String exportRequestCode,
        String soCode,
        String itemName,
        String description,
        Integer itemGroupId,
        Double requestQuantity,
        String note,
        String uom,
        Integer productId,
        //        Integer stockId,
        String stockId,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        String warehouseCode
    ) {
        this.id = id;
        this.productCode = productCode;
        this.woCode = woCode;
        this.exportRequestCode = exportRequestCode;
        this.soCode = soCode;
        this.itemName = itemName;
        this.description = description;
        this.itemGroupId = itemGroupId;
        this.requestQuantity = requestQuantity;
        this.note = note;
        this.uom = uom;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.stockId = stockId;
        this.productId = productId;
        this.warehouseCode = warehouseCode;
    }

    //material
    @QueryProjection
    public ItemExportDTO(
        Integer id,
        String productCode,
        String exportRequestCode,
        String itemName,
        String description,
        Integer itemGroupId,
        Double requestQuantity,
        Double unexportedQuantity,
        String note,
        String uom,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        //Integer stockId,
        String stockId,
        Integer materialId
    ) {
        this.id = id;
        this.productCode = productCode;
        this.exportRequestCode = exportRequestCode;
        this.itemName = itemName;
        this.description = description;
        this.itemGroupId = itemGroupId;
        this.requestQuantity = requestQuantity;
        this.unexportedQuantity = unexportedQuantity;
        this.note = note;
        this.uom = uom;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.stockId = stockId;
        this.materialId = materialId;
    }

    //Other
    @QueryProjection
    public ItemExportDTO(
        Integer id,
        String productCode,
        String exportRequestCode,
        String itemName,
        String description,
        Integer itemGroupId,
        Double requestQuantity,
        String note,
        String uom,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        //Integer stockId,
        String stockId,
        String warehouseCode,
        String itemCode
    ) {
        this.id = id;
        this.productCode = productCode;
        this.exportRequestCode = exportRequestCode;
        this.itemName = itemName;
        this.description = description;
        this.itemGroupId = itemGroupId;
        this.requestQuantity = requestQuantity;
        this.note = note;
        this.uom = uom;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.stockId = stockId;
        this.warehouseCode = warehouseCode;
        this.itemCode = itemCode;
    }

    @QueryProjection
    public ItemExportDTO(String productCode, Double quantity) {
        this.productCode = productCode;
        this.quantity = quantity;
    }

    //Lịch sử xuất kho logic
    @QueryProjection
    public ItemExportDTO(
        Integer id,
        String productCode,
        String gdnCode,
        String itemName,
        Integer itemGroupId,
        String description,
        String uom,
        Instant exportAt,
        Double exportQuantity,
        Instant createdAt,
        String warehouseName,
        Integer exportType
    ) {
        this.id = id;
        this.productCode = productCode;
        this.gdnCode = gdnCode;
        this.itemName = itemName;
        this.itemGroupId = itemGroupId;
        this.description = description;
        this.uom = uom;
        this.exportAt = exportAt;
        this.exportQuantity = exportQuantity;
        this.createdAt = createdAt;
        this.warehouseName = warehouseName;
        this.exportType = exportType;
    }

    //Lịch sử xuất kho vật lý
    @QueryProjection
    public ItemExportDTO(
        Integer id,
        String productCode,
        String gdnCode,
        String itemName,
        Integer itemGroupId,
        String description,
        String uom,
        Instant exportAt,
        Double exportQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.gdnCode = gdnCode;
        this.itemName = itemName;
        this.itemGroupId = itemGroupId;
        this.description = description;
        this.uom = uom;
        this.exportAt = exportAt;
        this.exportQuantity = exportQuantity;
    }

    // getAllItemMaterialByExportRequestCode
    // getAllItemOtherByExportRequestCode
    @QueryProjection
    public ItemExportDTO(
        Integer id,
        String productCode,
        String exportRequestCode,
        String itemName,
        String description,
        Integer itemGroupId,
        Double requestQuantity,
        Double unexportedQuantity,
        String note,
        String uom,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        //Integer stockId,
        String stockId,
        Integer materialId,
        String warehouseCode,
        String itemCode,
        Double issuedQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.exportRequestCode = exportRequestCode;
        this.itemName = itemName;
        this.description = description;
        this.itemGroupId = itemGroupId;
        this.requestQuantity = requestQuantity;
        this.unexportedQuantity = unexportedQuantity;
        this.note = note;
        this.uom = uom;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.stockId = stockId;
        this.materialId = materialId;
        this.warehouseCode = warehouseCode;
        this.itemCode = itemCode;
        this.issuedQuantity = issuedQuantity;
    }
}
