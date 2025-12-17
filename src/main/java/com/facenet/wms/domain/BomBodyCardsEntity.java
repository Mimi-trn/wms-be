package com.facenet.wms.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "aps_bom_body_cards")
public class BomBodyCardsEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "created_by")
    private String createdBy;
    @Basic
    @Column(name = "created_date")
    private Instant createdAt;
    @Basic
    @Column(name = "last_modified_by")
    private String updatedBy;
    @Basic
    @Column(name = "last_modified_date")
    private Instant updateAt;
    @Basic
    @Column(name = "bom_describe")
    private String bomDescribe;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive;
    @Basic
    @Column(name = "is_template")
    private Boolean isTemplate;
    @Basic
    @Column(name = "bom_note")
    private String bomNote;
    @Basic
    @Column(name = "bom_notice")
    private String bomNotice;
    @Basic
    @Column(name = "product_classify")
    private String productClassify;
    @Basic
    @Column(name = "product_code")
    private String productCode;
    @Basic
    @Column(name = "product_name")
    private String productName;
    @Basic
    @Column(name = "quantity")
    private Integer quantity;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "version")
    private String version;
    @Basic
    @Column(name = "bom_template_id")
    private Integer bomTemplateId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    public String getBomDescribe() {
        return bomDescribe;
    }

    public void setBomDescribe(String bomDescribe) {
        this.bomDescribe = bomDescribe;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isTemplate() {
        return isTemplate;
    }

    public void setTemplate(boolean template) {
        isTemplate = template;
    }

    public String getBomNote() {
        return bomNote;
    }

    public void setBomNote(String bomNote) {
        this.bomNote = bomNote;
    }

    public String getBomNotice() {
        return bomNotice;
    }

    public void setBomNotice(String bomNotice) {
        this.bomNotice = bomNotice;
    }

    public String getProductClassify() {
        return productClassify;
    }

    public void setProductClassify(String productClassify) {
        this.productClassify = productClassify;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Integer getBomTemplateId() {
        return bomTemplateId;
    }

    public void setBomTemplateId(Integer bomTemplateId) {
        this.bomTemplateId = bomTemplateId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Instant getUpdateAt() {
        return updateAt;
    }

    public void setUpdateAt(Instant updateAt) {
        this.updateAt = updateAt;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public Boolean getTemplate() {
        return isTemplate;
    }

    public void setTemplate(Boolean template) {
        isTemplate = template;
    }
}
