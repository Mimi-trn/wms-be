package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import java.util.List;
import lombok.*;
import org.apache.commons.lang3.StringUtils;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
//@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemDTO {

    private Integer id;
    private Double actualQuantity;
    private Double poQuantity;
    private Double amount;
    private String description;
    private Double discount;
    private Double exchangeRate;
    private String iqcCode;
    private Integer iqcStatus;
    private String itemCode;
    private String itemName;
    private String itemType;
    private String note;
    private Integer numberOfQc;
    private Double openQuantity;
    private Double requestQuantity;
    private String poCode;
    private String productCode;
    private Integer status;
    private String supplier;
    private String supplierName;
    private Double supplierQuantity;
    private Double supplierUnitPrice;
    private String supplierUom;
    private String uom;
    private String grnCode;
    private Integer itemGroupId;
    private Double remainQuantity;
    private Instant expiredDate;
    private Instant expiredDate2;
    private Instant importDate;
    private Instant importDate2;
    private String importRequestCode;
    private Double quantityInContract;
    private String consignmentContractCode;
    private Double unsortedQuantity;
    private String inventoryRequestCode;
    private String inventoryFormCode;
    private Double inventoryQuantity;
    private Integer inventoryStatus;
    private Double differenceQuantity;
    private String woCode;
    private String partNumber;
    private String lotNumber;
    private Integer productId;
    private Integer tax;
    private Integer purchaseOrderId;
    private Integer poItemId;
    private Double qcQuantity;
    private Instant createdAt;
    private Instant createdAt2;
    private String warehouseCode;
    private String warehouseName;
    private Integer importType;
    private List<PackageDTO> listPackage;
    private Integer lineNumber;
    private Double auditQuantity;
    private String conclusion;

    public ItemDTO(String productCode, String itemName, String description, String uom, Double openQuantity) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.description = description;
        this.uom = uom;
        this.openQuantity = openQuantity;
    }

    public Boolean isValidPO() {
        return (
            !StringUtils.isEmpty(this.productCode) &&
            (
                StringUtils.isEmpty(this.poCode) ||
                (!StringUtils.isEmpty(this.poCode) && !StringUtils.isEmpty(this.supplier) && !StringUtils.isEmpty(this.supplierUom))
            ) &&
            !StringUtils.isEmpty(this.uom) &&
            this.exchangeRate != null &&
            this.supplierQuantity != null &&
            this.supplierUnitPrice != null &&
            this.exchangeRate >= 0 &&
            this.supplierQuantity >= 0 &&
            this.supplierUnitPrice >= 0 &&
            this.discount >= 0
        );
    }

    public Boolean isValid() {
        return (
            !StringUtils.isEmpty(this.productCode) &&
            (
                StringUtils.isEmpty(this.poCode) ||
                (!StringUtils.isEmpty(this.poCode) && !StringUtils.isEmpty(this.supplier) && !StringUtils.isEmpty(this.supplierUom))
            )
        );
    }

    @QueryProjection
    public ItemDTO(
        Integer id,
        String productCode,
        String grnCode,
        String itemName,
        String description,
        String uom,
        Instant expiredDate,
        Instant importDate
    ) {
        this.id = id;
        this.productCode = productCode;
        this.grnCode = grnCode;
        this.itemName = itemName;
        this.description = description;
        this.uom = uom;
        this.expiredDate = expiredDate;
        this.importDate = importDate;
    }

    //Lịch sử nhập kho logic
    @QueryProjection
    public ItemDTO(
        Integer id,
        String productCode,
        String grnCode,
        String itemName,
        Integer itemGroupId,
        String description,
        String uom,
        Instant expiredDate,
        Double remainQuantity,
        Instant createdAt,
        String warehouseName,
        Integer importType
    ) {
        this.id = id;
        this.productCode = productCode;
        this.grnCode = grnCode;
        this.itemName = itemName;
        this.itemGroupId = itemGroupId;
        this.description = description;
        this.uom = uom;
        this.expiredDate = expiredDate;
        this.remainQuantity = remainQuantity;
        this.createdAt = createdAt;
        this.warehouseName = warehouseName;
        this.importType = importType;
    }

    //Lịch sử nhập kho vật lý
    @QueryProjection
    public ItemDTO(
        Integer id,
        String productCode,
        String grnCode,
        String itemName,
        Integer itemGroupId,
        String description,
        String uom,
        Instant expiredDate,
        Double remainQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.grnCode = grnCode;
        this.itemName = itemName;
        this.itemGroupId = itemGroupId;
        this.description = description;
        this.uom = uom;
        this.expiredDate = expiredDate;
        this.remainQuantity = remainQuantity;
    }

    // getItemForInventory
    @QueryProjection
    public ItemDTO(
        Integer id,
        String description,
        String itemName,
        String productCode,
        String uom,
        Double remainQuantity,
        String inventoryRequestCode,
        String inventoryFormCode,
        Double inventoryQuantity,
        Double differenceQuantity,
        Integer inventoryStatus,
        Integer status
    ) {
        this.id = id;
        this.description = description;
        this.itemName = itemName;
        this.productCode = productCode;
        this.uom = uom;
        this.remainQuantity = remainQuantity;
        this.inventoryRequestCode = inventoryRequestCode;
        this.inventoryFormCode = inventoryFormCode;
        this.inventoryQuantity = inventoryQuantity;
        this.differenceQuantity = differenceQuantity;
        this.inventoryStatus = inventoryStatus;
        this.status = status;
    }

    @QueryProjection
    public ItemDTO(
        Integer id,
        String productCode,
        String itemName,
        String description,
        String note,
        Instant expiredDate,
        String uom,
        Double requestQuantity
    ) {
        this.id = id;
        this.productCode = productCode;
        this.note = note;
        this.itemName = itemName;
        this.requestQuantity = requestQuantity;
        this.description = description;
        this.uom = uom;
        this.expiredDate = expiredDate;
    }

    // Constructor for itemImport
    @QueryProjection
    public ItemDTO(
        Integer id,
        Double actualQuantity,
        String itemName,
        Double requestQuantity,
        String productCode,
        String uom,
        String importRequestCode,
        Integer lineNumber
    ) {
        this.id = id;
        this.actualQuantity = actualQuantity;
        this.itemName = itemName;
        this.requestQuantity = requestQuantity;
        this.productCode = productCode;
        this.uom = uom;
        this.importRequestCode = importRequestCode;
        this.lineNumber = lineNumber;
    }
}
