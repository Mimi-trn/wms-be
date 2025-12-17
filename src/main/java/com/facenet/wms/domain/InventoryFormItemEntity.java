package com.facenet.wms.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.Comment;

@Entity
@Table(name = "wms_inventory_form_item")
public class InventoryFormItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "uom")
    private String uom;

    @Column(name = "remain_quantity")
    @Comment("Số lượng tồn kho theo hệ thống")
    private Double remainQuantity = 0D;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "inventory_form_code")
    private String inventoryFormCode;

    @Column(name = "audit_quantity")
    @Comment("Số lượng kiểm kê thực tế")
    private  Double auditQuantity;

    @Column(name = "difference_quantity")
    @Comment("Số lượng chênh lệch")
    private Double differenceQuantity;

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
}
