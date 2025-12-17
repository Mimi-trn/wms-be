package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "qms_pqc_request_export")
public class QmsPqcRequestExportEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private int id;
    @Basic
    @Column(name = "request_id")
    private String requestId;
    @Basic
    @Column(name = "request_user")
    private String requestUser;
    @Basic
    @Column(name = "request_time")
    private Timestamp requestTime;
    @Basic
    @Column(name = "request_total")
    private Integer requestTotal;
    @Basic
    @Column(name = "receiver")
    private String receiver;
    @Basic
    @Column(name = "exporter")
    private String exporter;
    @Basic
    @Column(name = "export_time")
    private Timestamp exportTime;
    @Basic
    @Column(name = "so_code")
    private String soCode;
    @Basic
    @Column(name = "production_code")
    private String productionCode;
    @Basic
    @Column(name = "created_at")
    private Timestamp createdAt;
    @Basic
    @Column(name = "created_by")
    private String createdBy;
    @Basic
    @Column(name = "updated_at")
    private Timestamp updatedAt;
    @Basic
    @Column(name = "updated_by")
    private String updatedBy;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "is_active")
    private Integer isActive;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QmsPqcRequestExportEntity that = (QmsPqcRequestExportEntity) o;
        return id == that.id && Objects.equals(requestId, that.requestId) && Objects.equals(requestUser, that.requestUser) && Objects.equals(requestTime, that.requestTime) && Objects.equals(requestTotal, that.requestTotal) && Objects.equals(receiver, that.receiver) && Objects.equals(exporter, that.exporter) && Objects.equals(exportTime, that.exportTime) && Objects.equals(soCode, that.soCode) && Objects.equals(productionCode, that.productionCode) && Objects.equals(createdAt, that.createdAt) && Objects.equals(createdBy, that.createdBy) && Objects.equals(updatedAt, that.updatedAt) && Objects.equals(updatedBy, that.updatedBy) && Objects.equals(status, that.status) && Objects.equals(isActive, that.isActive);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, requestId, requestUser, requestTime, requestTotal, receiver, exporter, exportTime, soCode, productionCode, createdAt, createdBy, updatedAt, updatedBy, status, isActive);
    }
}
