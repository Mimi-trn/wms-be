package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;

public class InventoryFormItemDTO {

    private Integer id;
    private String productCode;
    private String itemName;
    private String uom;
    private Double remainQuantity;
    private Boolean isActive;
    private String inventoryFormCode;
    private  Double auditQuantity;
    private Double differenceQuantity;
    private Double totalStockQuantity;

    public InventoryFormItemDTO() {
    }

    /**
     * getItemForInventory
     */
    @QueryProjection
    public InventoryFormItemDTO(Integer id, String productCode, String itemName, String uom, Double remainQuantity, Boolean isActive, String inventoryFormCode, Double auditQuantity, Double differenceQuantity) {
        this.id = id;
        this.productCode = productCode;
        this.itemName = itemName;
        this.uom = uom;
        this.remainQuantity = remainQuantity;
        this.isActive = isActive;
        this.inventoryFormCode = inventoryFormCode;
        this.auditQuantity = auditQuantity;
        this.differenceQuantity = differenceQuantity;
    }

    /**
     * Getter, Setter
     */
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public Double getRemainQuantity() {
        return remainQuantity;
    }

    public void setRemainQuantity(Double remainQuantity) {
        this.remainQuantity = remainQuantity;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public String getInventoryFormCode() {
        return inventoryFormCode;
    }

    public void setInventoryFormCode(String inventoryFormCode) {
        this.inventoryFormCode = inventoryFormCode;
    }

    public Double getAuditQuantity() {
        return auditQuantity;
    }

    public void setAuditQuantity(Double auditQuantity) {
        this.auditQuantity = auditQuantity;
    }

    public Double getDifferenceQuantity() {
        return differenceQuantity;
    }

    public void setDifferenceQuantity(Double differenceQuantity) {
        this.differenceQuantity = differenceQuantity;
    }

    public Double getTotalStockQuantity() {
        return totalStockQuantity;
    }

    public void setTotalStockQuantity(Double totalStockQuantity) {
        this.totalStockQuantity = totalStockQuantity;
    }
}
