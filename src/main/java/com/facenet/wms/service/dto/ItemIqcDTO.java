package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemIqcDTO {

    private String importRequestCode;
    private String poCode;
    private String consignmentContractCode;
    private String grnCode;
    private String itemName;
    private Integer itemGroupId;
    private Double poQuantity;
    private String description;
    private String itemCode;
    private String itemType;
    private String note;
    private Integer iqcStatus;
    private String supplier;
    private String unit;
    private Timestamp importDate;
    private String original;

    public ItemIqcDTO(ItemDTO itemDTO) {
        this.importRequestCode = itemDTO.getImportRequestCode();
        this.poCode = itemDTO.getPoCode();
        this.consignmentContractCode = itemDTO.getConsignmentContractCode();
        this.grnCode = itemDTO.getGrnCode();
        this.itemName = itemDTO.getItemName();
        this.itemGroupId = itemDTO.getItemGroupId();
        this.poQuantity = itemDTO.getPoQuantity();
        this.description = itemDTO.getDescription();
        this.itemCode = itemDTO.getProductCode();
        this.itemType = itemDTO.getItemType();
        this.note = itemDTO.getNote();
        this.iqcStatus = itemDTO.getStatus();
        this.supplier = itemDTO.getSupplier();
        this.unit = itemDTO.getUom();
        if (itemDTO.getImportDate() != null) {
            this.importDate = Timestamp.from(itemDTO.getImportDate());
        }
    }
}
