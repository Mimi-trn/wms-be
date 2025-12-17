package com.facenet.wms.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "aps_production_requirements")
public class ProductionRequirementsEntity {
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
    private Instant updatedAt;
    @Basic
    @Column(name = "card_name")
    private String cardName;
    @Basic
    @Column(name = "customer")
    private String customer;
    @Basic
    @Column(name = "delivery_date")
    private Instant deliveryAt;
    @Basic
    @Column(name = "end_date")
    private Instant endAt;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive;
    @Basic
    @Column(name = "po_number")
    private String poNumber;
    @Basic
    @Column(name = "priority")
    private Integer priority;
    @Basic
    @Column(name = "production_code")
    private String productionCode;
    @Basic
    @Column(name = "quantity_requirement")
    private Integer quantityRequirement;
    @Basic
    @Column(name = "sales_order_code")
    private String salesOrderCode;
    @Basic
    @Column(name = "sender")
    private String sender;
    @Basic
    @Column(name = "start_date")
    private Instant startAt;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "total_quantity")
    private Integer totalQuantity;
    @Basic
    @Column(name = "tech_form_id")
    private Integer techFormId;
    @Basic
    @Column(name = "bom_bc_id")
    private Integer bomBcId;
    @Basic
    @Column(name = "product_code")
    private String productCode;
    @Basic
    @Column(name = "deleted_date")
    private Instant deletedAt;
    @Basic
    @Column(name = "deteled_by")
    private String deteledBy;
    @Basic
    @Column(name = "customer_code")
    private String customerCode;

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
    public String getCardName() {
        return cardName;
    }
    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }
    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getProductionCode() {
        return productionCode;
    }

    public void setProductionCode(String productionCode) {
        this.productionCode = productionCode;
    }

    public Integer getQuantityRequirement() {
        return quantityRequirement;
    }

    public void setQuantityRequirement(Integer quantityRequirement) {
        this.quantityRequirement = quantityRequirement;
    }

    public String getSalesOrderCode() {
        return salesOrderCode;
    }

    public void setSalesOrderCode(String salesOrderCode) {
        this.salesOrderCode = salesOrderCode;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }
    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Integer getTechFormId() {
        return techFormId;
    }

    public void setTechFormId(Integer techFormId) {
        this.techFormId = techFormId;
    }

    public Integer getBomBcId() {
        return bomBcId;
    }

    public void setBomBcId(Integer bomBcId) {
        this.bomBcId = bomBcId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getDeteledBy() {
        return deteledBy;
    }

    public void setDeteledBy(String deteledBy) {
        this.deteledBy = deteledBy;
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

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getDeliveryAt() {
        return deliveryAt;
    }

    public void setDeliveryAt(Instant deliveryAt) {
        this.deliveryAt = deliveryAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public void setEndAt(Instant endAt) {
        this.endAt = endAt;
    }

    public Instant getStartAt() {
        return startAt;
    }

    public void setStartAt(Instant startAt) {
        this.startAt = startAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }


}
