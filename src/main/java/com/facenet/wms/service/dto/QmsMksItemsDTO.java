package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QmsMksItemsDTO extends ItemExportDTO{
    private String importRequestCode;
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
    private String poCode;
    private String productCode;
    private Integer status;
    private String supplier;
    private Double supplierQuantity;
    private Double supplierUnitPrice;
    private String supplierUom;
    private String uom;
    private String grnCode;
    private Boolean errorStatus;
    private Double requestQuantity;
    private Double requestQuantityNg;
    private Double inventoryQuantity;
    private String warehouse;

    public QmsMksItemsDTO(ItemDTO itemDTO) {
        this.importRequestCode = itemDTO.getImportRequestCode();
        this.actualQuantity = itemDTO.getActualQuantity();
        this.poQuantity = itemDTO.getPoQuantity();
        this.amount = itemDTO.getAmount();
        this.description = itemDTO.getDescription();
        this.discount = itemDTO.getDiscount();
        this.exchangeRate = itemDTO.getExchangeRate();
        this.iqcCode = itemDTO.getIqcCode();
        this.iqcStatus = itemDTO.getIqcStatus();
        this.itemName = itemDTO.getItemName();
        this.itemType = itemDTO.getItemType();
        this.note = itemDTO.getNote();
        this.numberOfQc = itemDTO.getNumberOfQc();
        this.openQuantity = itemDTO.getOpenQuantity();
        this.poCode = itemDTO.getPoCode();
        this.productCode = itemDTO.getProductCode();
        this.status = itemDTO.getStatus();
        this.supplier = itemDTO.getSupplier();
        this.supplierQuantity = itemDTO.getSupplierQuantity();
        this.supplierUnitPrice = itemDTO.getSupplierUnitPrice();
        this.supplierUom = itemDTO.getSupplierUom();
        this.uom = itemDTO.getUom();
        this.grnCode = itemDTO.getGrnCode();
        this.requestQuantity = itemDTO.getRequestQuantity();
    }

    @QueryProjection
    public QmsMksItemsDTO(
        String productCode,
        String itemName,
        String uom,
        String description,
        Double actualQuantity
    ) {
        this.productCode = productCode;
        this.itemName = itemName;
        this.uom = uom;
        this.description = description;
        this.actualQuantity = actualQuantity;
    }
}
