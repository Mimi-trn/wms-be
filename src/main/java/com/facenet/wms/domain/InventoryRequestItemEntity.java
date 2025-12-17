package com.facenet.wms.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.Comment;


@Entity
@Table(name = "wms_inventory_request_item")
public class InventoryRequestItemEntity {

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

    @Column(name = "inventory_request_code")
    private String inventoryRequestCode;

    @Column(name = "audit_quantity")
    @Comment("Số lượng kiểm kê thực tế")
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
