package com.facenet.wms.domain;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "wms_production_requirement_items")
public class ProductionRequirementItemsEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "classify")
    private String classify;
    @Basic
    @Column(name = "material_code")
    private String materialCode;
    @Basic
    @Column(name = "material_name")
    private String materialName;
    @Basic
    @Column(name = "material_tech_name")
    private String materialTechName;
    @Basic
    @Column(name = "quantity")
    private Double quantity;
    @Basic
    @Column(name = "quota")
    private String quota;
    @Basic
    @Column(name = "remarks")
    private String remarks;
    @Basic
    @Column(name = "unit")
    private String unit;
    @Basic
    @Column(name = "version")
    private String version;
    @Basic
    @Column(name = "bom_body_card_id")
    private Integer bomBodyCardId;
    @Basic
    @Column(name = "is_holded")
    private Boolean isHolded = false;
    @Basic
    @Column(name = "quantity_hold")
    private Double quantityHold;
    @Basic
    @Column(name = "tech_form_id")
    private Integer techFormId;
    @Basic
    @Column(name = "tech_form_code")
    private String techFormCode;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getClassify() {
        return classify;
    }

    public void setClassify(String classify) {
        this.classify = classify;
    }

    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getMaterialTechName() {
        return materialTechName;
    }

    public void setMaterialTechName(String materialTechName) {
        this.materialTechName = materialTechName;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public String getQuota() {
        return quota;
    }

    public void setQuota(String quota) {
        this.quota = quota;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Integer getBomBodyCardId() {
        return bomBodyCardId;
    }

    public void setBomBodyCardId(Integer bomBodyCardId) {
        this.bomBodyCardId = bomBodyCardId;
    }

    public Boolean getIsHolded() {
        return isHolded;
    }

    public void setIsHolded(Boolean holded) {
        isHolded = holded;
    }

    public Double getQuantityHold() {
        return quantityHold;
    }

    public void setQuantityHold(Double quantityHold) {
        this.quantityHold = quantityHold;
    }

    public Integer getTechFormId() {
        return techFormId;
    }

    public void setTechFormId(Integer techFormId) {
        this.techFormId = techFormId;
    }

    public String getTechFormCode() {
        return techFormCode;
    }

    public void setTechFormCode(String techFormCode) {
        this.techFormCode = techFormCode;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductionRequirementItemsEntity that = (ProductionRequirementItemsEntity) o;
        return id == that.id && isHolded == that.isHolded && Objects.equals(classify, that.classify) && Objects.equals(materialCode, that.materialCode) && Objects.equals(materialName, that.materialName) && Objects.equals(materialTechName, that.materialTechName) && Objects.equals(quantity, that.quantity) && Objects.equals(quota, that.quota) && Objects.equals(remarks, that.remarks) && Objects.equals(unit, that.unit) && Objects.equals(version, that.version) && Objects.equals(bomBodyCardId, that.bomBodyCardId) && Objects.equals(quantityHold, that.quantityHold) && Objects.equals(techFormId, that.techFormId) && Objects.equals(techFormCode, that.techFormCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, classify, materialCode, materialName, materialTechName, quantity, quota, remarks, unit, version, bomBodyCardId, isHolded, quantityHold, techFormId, techFormCode);
    }
}
