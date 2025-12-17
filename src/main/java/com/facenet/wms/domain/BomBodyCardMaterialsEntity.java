package com.facenet.wms.domain;

import jakarta.persistence.*;


@Entity
@Table(name = "aps_bom_body_card_materials")
public class BomBodyCardMaterialsEntity {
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
    private String uom;
    @Basic
    @Column(name = "version")
    private String version;
    @Basic
    @Column(name = "bom_body_card_id")
    private Integer bomBodyCardId;
//    @Basic
//    @Column(name = "quantity_hold")
//    private Double quantityHold;
//    @Basic
//    @Column(name = "is_holded")
//    private Boolean isHolded;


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

//    public Double getQuantityHold() {
//        return quantityHold;
//    }
//
//    public void setQuantityHold(Double quantityHold) {
//        this.quantityHold = quantityHold;
//    }
//
//    public Boolean getIsHolded() {
//        return isHolded;
//    }
//
//    public void setIsHolded(Boolean holded) {
//        isHolded = holded;
//    }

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

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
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
}
