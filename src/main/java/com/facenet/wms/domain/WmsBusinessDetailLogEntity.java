package com.facenet.wms.domain;

import io.smallrye.common.constraint.NotNull;
import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "wms_business_detail_log", schema = "master_data_management", catalog = "")
@EntityListeners(AuditingEntityListener.class)
public class WmsBusinessDetailLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "blSeqGen")
    @GenericGenerator(name = "blSeqGen", strategy = "increment")
    private int id;
//    @Basic
//    @Column(name = "business_log_id")
//    private int businessLogId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_log_id", nullable = false)
    private WmsBusinessLogEntity businessLogId;
    @Basic
    @Column(name = "field_name")
    private String fieldName;
    @Basic
    @Column(name = "last_value")
    private String lastValue;
    @Basic
    @Column(name = "new_value")
    private String newValue;
    @Basic
    @Column(name = "created_at")
    @CreatedDate
    private Timestamp createdAt = Timestamp.from(Instant.now());

    public WmsBusinessDetailLogEntity newValue(String newValue) {
        this.newValue = newValue;
        return this;
    }

    public WmsBusinessDetailLogEntity lastValue(String lastValue) {
        this.lastValue = lastValue;
        return this;
    }

    public WmsBusinessDetailLogEntity fieldName(String fieldName) {
        this.fieldName = fieldName;
        return this;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

//    public int getBusinessLogId() {
//        return businessLogId;
//    }
//
//    public void setBusinessLogId(int businessLogId) {
//        this.businessLogId = businessLogId;
//    }


    public WmsBusinessLogEntity getBusinessLogId() {
        return businessLogId;
    }

    public void setBusinessLogId(WmsBusinessLogEntity businessLogId) {
        this.businessLogId = businessLogId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getLastValue() {
        return lastValue;
    }

    public void setLastValue(String lastValue) {
        this.lastValue = lastValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WmsBusinessDetailLogEntity that = (WmsBusinessDetailLogEntity) o;
        return id == that.id && businessLogId == that.businessLogId && Objects.equals(fieldName, that.fieldName) && Objects.equals(lastValue, that.lastValue) && Objects.equals(newValue, that.newValue) && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, businessLogId, fieldName, lastValue, newValue, createdAt);
    }
}
