package com.facenet.wms.service.dto;


public class InventoryRequestItemDTO {

    private Integer id;
    private String productCode;
    private String itemName;
    private String uom;
    private Double remainQuantity ;
    private Boolean isActive;
    private String inventoryRequestCode;
    private  Double auditQuantity;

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

    public String getInventoryRequestCode() {
        return inventoryRequestCode;
    }

    public void setInventoryRequestCode(String inventoryRequestCode) {
        this.inventoryRequestCode = inventoryRequestCode;
    }

    public Double getAuditQuantity() {
        return auditQuantity;
    }

    public void setAuditQuantity(Double auditQuantity) {
        this.auditQuantity = auditQuantity;
    }
}
