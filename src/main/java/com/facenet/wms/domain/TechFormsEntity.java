package com.facenet.wms.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "aps_tech_forms")
public class TechFormsEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "lot_number")
    private Integer lotNumber;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive;
    @Basic
    @Column(name = "total_lot_number")
    private Integer totalLotNumber;
    @Basic
    @Column(name = "priority")
    private Integer priority;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "approved_by")
    private String approvedBy;
    @Basic
    @Column(name = "checked_by")
    private String checkedBy;
    @Basic
    @Column(name = "reason")
    private String reason;
    @Basic
    @Column(name = "created_date")
    private Instant createdAt;
    @Basic
    @Column(name = "created_by")
    private String createdBy;
    @Basic
    @Column(name = "last_modified_date")
    private Instant updatedAt;
    @Basic
    @Column(name = "last_modified_by")
    private String updatedBy;
    @Basic
    @Column(name = "deleted_date")
    private Instant deletedAt;
    @Basic
    @Column(name = "deleted_by")
    private String deletedBy;
    @Basic
    @Column(name = "tech_form_code")
    private String techFormCode;
    @Basic
    @Column(name = "tech_form_name")
    private String techFormName;
    @Basic
    @Column(name = "start_date")
    private Instant startAt;
    @Basic
    @Column(name = "end_date")
    private Instant endAt;
    @Basic
    @Column(name = "note")
    private String note;
    @Basic
    @Column(name = "wh_status")
    private Integer whStatus = 1;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(Integer lotNumber) {
        this.lotNumber = lotNumber;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public Integer getTotalLotNumber() {
        return totalLotNumber;
    }

    public void setTotalLotNumber(Integer totalLotNumber) {
        this.totalLotNumber = totalLotNumber;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getCheckedBy() {
        return checkedBy;
    }

    public void setCheckedBy(String checkedBy) {
        this.checkedBy = checkedBy;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    public String getDeletedBy() {
        return deletedBy;
    }
    public void setDeletedBy(String deletedBy) {
        this.deletedBy = deletedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public String getTechFormCode() {
        return techFormCode;
    }

    public void setTechFormCode(String techFromCode) {
        this.techFormCode = techFromCode;
    }

    public String getTechFormName() {
        return techFormName;
    }

    public void setTechFormName(String techFromName) {
        this.techFormName = techFromName;
    }

    public Instant getStartAt() {
        return startAt;
    }

    public void setStartAt(Instant startAt) {
        this.startAt = startAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public void setEndAt(Instant endAt) {
        this.endAt = endAt;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getWhStatus() {
        return whStatus;
    }

    public void setWhStatus(Integer whStatus) {
        this.whStatus = whStatus;
    }
}
