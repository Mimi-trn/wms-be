package com.facenet.wms.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "wms_business_log", schema = "master_data_management", catalog = "")
@EntityListeners(AuditingEntityListener.class)
public class WmsBusinessLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "blSeqGen")
    @GenericGenerator(name = "blSeqGen", strategy = "increment")
    @Column(name = "id")
    private int id;
    @Basic
    @Column(name = "action_name")
    private String actionName;
    @Basic
    @Column(name = "function_name")
    private String functionName;
    @Basic
    @Column(name = "user-name")
    private String userName;
    @Basic
    @Column(name = "error_code")
    private String errorCode;
    @Basic
    @Column(name = "error_description")
    private String errorDescription;
    @Basic
    @CreatedDate
    @Column(name = "created_at")
    private Timestamp createdAt = Timestamp.from(Instant.now());

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getActionName() {
        return actionName;
    }

    public void setActionName(String actionName) {
        this.actionName = actionName;
    }

    public String getFunctionName() {
        return functionName;
    }

    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorDescription() {
        return errorDescription;
    }

    public void setErrorDescription(String errorDescription) {
        this.errorDescription = errorDescription;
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
        WmsBusinessLogEntity that = (WmsBusinessLogEntity) o;
        return id == that.id && Objects.equals(actionName, that.actionName) && Objects.equals(functionName, that.functionName) && Objects.equals(userName, that.userName) && Objects.equals(errorCode, that.errorCode) && Objects.equals(errorDescription, that.errorDescription) && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, actionName, functionName, userName, errorCode, errorDescription, createdAt);
    }
}
