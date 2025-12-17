package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockDTO {

    private Integer id;

    private String UID;

    private String productCode;
    private String itemCode;
    private String itemName;
    private Integer itemGroup;
    private Integer warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private String description;
    private String uom;
    private Double minQuantity;
    private Double remainQuantity;
    private Double holdQuantity;
    private Double availableQuantity;
    private String locationWarehouseCode;
    private String locationWarehouseName;
    private Double totalImportQuantity;
    private Double totalExportQuantity;
    private String grnCode;
    private Instant expiredDate;
    private Instant expiredDate2;
    private Integer importType;
    private Integer exportType;
    private Instant createdAt;
    private Instant createdAt2;
    private String gdnCode;
    private Double exportQuantity;
    private Double importQuantity;
    private Instant exportAt;
    private Instant exportAt2;
    private Double remainFirstPeriod;
    private Instant startDate;
    private Instant endDate;
    private List<String> productCodeList;
    private List<String> productList;
    private List<String> locationWarehouseList;
    private List<String> warehouseCodeList;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
    private Boolean isActive;
    private Double stockQuantity;
    private String locationCode;
    private String locationName;

    //tồn kho theo kho logic
    @QueryProjection
    public StockDTO(
        Integer id,
        String productCode,
        String itemName,
        Integer warehouseId,
        String warehouseCode,
        String warehouseName,
        Integer itemGroup,
        String description,
        String uom,
        Double minQuantity,
        Double remainQuantity,
        Double holdQuantity,
        Double availableQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.itemName = itemName;
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.itemGroup = itemGroup;
        this.description = description;
        this.uom = uom;
        this.minQuantity = minQuantity;
        this.remainQuantity = remainQuantity;
        this.holdQuantity = holdQuantity;
        this.availableQuantity = availableQuantity;
    }

    @QueryProjection
    public StockDTO(String locationWarehouseCode, String locationWarehouseName, Double remainQuantity) {
        this.locationWarehouseCode = locationWarehouseCode;
        this.locationWarehouseName = locationWarehouseName;
        this.remainQuantity = remainQuantity;
    }

    @QueryProjection
    public StockDTO(String productCode, Double remainQuantity) {
        this.productCode = productCode;
        this.remainQuantity = remainQuantity;
    }

    @QueryProjection
    public StockDTO(
        String productCode,
        String itemName,
        Integer itemGroup,
        Integer warehouseId,
        String warehouseCode,
        String warehouseName,
        String description,
        String uom,
        Double remainQuantity
    ) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.itemGroup = itemGroup;
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.description = description;
        this.uom = uom;
        this.remainQuantity = remainQuantity;
    }

    @QueryProjection
    public StockDTO(
        String productCode,
        String itemName,
        Integer itemGroup,
        Integer warehouseId,
        String warehouseCode,
        String warehouseName,
        String description,
        String uom,
        Double remainQuantity,
        Double availableQuantity,
        Double totalImportQuantity,
        Double totalExportQuantity
    ) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.itemGroup = itemGroup;
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.description = description;
        this.uom = uom;
        this.remainQuantity = remainQuantity;
    }

    //Xuất báo cáo Mkv
    @QueryProjection
    public StockDTO(
        String productCode,
        String itemName,
        String description,
        String locationWarehouseCode,
        String locationWarehouseName,
        Integer itemGroup,
        String uom,
        Double remainQuantity,
        Double availableQuantity,
        Double totalImportQuantity,
        Double totalExportQuantity
    ) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.description = description;
        this.locationWarehouseCode = locationWarehouseCode;
        this.locationWarehouseName = locationWarehouseName;
        this.itemGroup = itemGroup;
        this.uom = uom;
        this.remainQuantity = remainQuantity;
        this.availableQuantity = availableQuantity;
        this.totalImportQuantity = totalImportQuantity;
        this.totalExportQuantity = totalExportQuantity;
    }

    // Tổng tồn kho
    @QueryProjection
    public StockDTO(String productCode, String itemName, String description, String uom, Double remainQuantity) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.description = description;
        this.uom = uom;
        this.remainQuantity = remainQuantity;
    }

    @QueryProjection
    public StockDTO(String productCode, String itemName) {
        this.productCode = productCode;
        this.itemName = itemName;
    }

    @QueryProjection
    public StockDTO(
        String UID,
        String productCode,
        String itemName,
        Integer warehouseId,
        String warehouseCode,
        String warehouseName,
        Integer itemGroup,
        String description,
        String uom,
        Double remainQuantity,
        Double holdQuantity,
        Double availableQuantity
    ) {
        this.UID = UID;
        this.productCode = productCode;
        this.itemName = itemName;
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.itemGroup = itemGroup;
        this.description = description;
        this.uom = uom;
        //        this.minQuantity = minQuantity;
        this.remainQuantity = remainQuantity;
        this.holdQuantity = holdQuantity;
        this.availableQuantity = availableQuantity;
    }

    //Lịch sử nhập kho
    @QueryProjection
    public StockDTO(
        Integer id,
        String productCode,
        String grnCode,
        String itemName,
        Integer itemGroup,
        String description,
        String uom,
        Instant expiredDate,
        Double importQuantity,
        Instant createdAt,
        String warehouseCode,
        String warehouseName,
        Integer importType
    ) {
        this.id = id;
        this.productCode = productCode;
        this.grnCode = grnCode;
        this.itemName = itemName;
        this.itemGroup = itemGroup;
        this.description = description;
        this.uom = uom;
        this.expiredDate = expiredDate;
        this.importQuantity = importQuantity;
        this.createdAt = createdAt;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.importType = importType;
    }

    //Lịch sử xuất kho
    @QueryProjection
    public StockDTO(
        Integer id,
        String productCode,
        String gdnCode,
        String itemName,
        Integer itemGroup,
        String description,
        String uom,
        Instant exportAt,
        Instant createdAt,
        String warehouseCode,
        String warehouseName,
        Integer exportType,
        Double exportQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.gdnCode = gdnCode;
        this.itemName = itemName;
        this.itemGroup = itemGroup;
        this.description = description;
        this.uom = uom;
        this.exportAt = exportAt;
        this.createdAt = createdAt;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.exportType = exportType;
        this.exportQuantity = exportQuantity;
    }

    //Xuất báo cáo Mks
    @QueryProjection
    public StockDTO(
        String productCode,
        String itemName,
        String warehouseCode,
        String warehouseName,
        Double remainFirstPeriod,
        Double totalImportQuantity,
        Double totalExportQuantity
    ) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        if (remainFirstPeriod == null) {
            this.remainFirstPeriod = 0D;
        } else {
            this.remainFirstPeriod = remainFirstPeriod;
        }
        this.totalImportQuantity = totalImportQuantity;
        if (totalExportQuantity == null) {
            this.totalExportQuantity = 0D;
        } else {
            this.totalExportQuantity = totalExportQuantity;
        }
    }

    //Xuất báo cáo Mks V2
    @QueryProjection
    public StockDTO(String productCode, String itemName, Double remainFirstPeriod, String warehouseCode, String warehouseName) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        if (remainFirstPeriod == null) {
            this.remainFirstPeriod = 0D;
        } else {
            this.remainFirstPeriod = remainFirstPeriod;
        }
    }

    //Lịch sử xuất kho vật lý
    @QueryProjection
    public StockDTO(
        Integer id,
        String productCode,
        String gdnCode,
        String itemName,
        Integer itemGroup,
        String description,
        String uom,
        Instant exportAt,
        Double exportQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.gdnCode = gdnCode;
        this.itemName = itemName;
        this.itemGroup = itemGroup;
        this.description = description;
        this.uom = uom;
        this.exportAt = exportAt;
        this.exportQuantity = exportQuantity;
    }

    @QueryProjection
    public StockDTO(String UID, Double totalImportQuantity, Double totalExportQuantity) {
        this.UID = UID;
        this.totalImportQuantity = totalImportQuantity;
        this.totalExportQuantity = totalExportQuantity;
    }

    @QueryProjection
    public StockDTO(
        Integer id,
        String itemCode,
        String itemName,
        String warehouseCode,
        String warehouseName,
        String description,
        String uom,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        Boolean isActive,
        Double stockQuantity
    ) {
        this.id = id;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.description = description;
        this.uom = uom;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.isActive = isActive;
        this.stockQuantity = stockQuantity;
    }

    @QueryProjection

    public StockDTO(Integer id, String itemCode, String itemName, String warehouseCode, String warehouseName, Double stockQuantity, String locationCode, String locationName) {
        this.id = id;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.stockQuantity = stockQuantity;
        this.locationCode = locationCode;
        this.locationName = locationName;
    }
}
