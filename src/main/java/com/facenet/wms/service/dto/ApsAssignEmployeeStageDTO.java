package com.facenet.wms.service.dto;

import java.io.Serializable;
import java.sql.Timestamp;

public class ApsAssignEmployeeStageDTO implements Serializable {
    private Long id;
    private String employeeCode;
    private String employeeName;
    private Long woStageId;
    private Timestamp expectedStartTime;
    private Timestamp expectedEndTime;
    private Long expectedQuantity;
    private Timestamp realStartTime;
    private Timestamp realEndTime;
    private Long realQuantity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Long getWoStageId() {
        return woStageId;
    }

    public void setWoStageId(Long woStageId) {
        this.woStageId = woStageId;
    }

    public Timestamp getExpectedStartTime() {
        return expectedStartTime;
    }

    public void setExpectedStartTime(Timestamp expectedStartTime) {
        this.expectedStartTime = expectedStartTime;
    }

    public Timestamp getExpectedEndTime() {
        return expectedEndTime;
    }

    public void setExpectedEndTime(Timestamp expectedEndTime) {
        this.expectedEndTime = expectedEndTime;
    }

    public Long getExpectedQuantity() {
        return expectedQuantity;
    }

    public void setExpectedQuantity(Long expectedQuantity) {
        this.expectedQuantity = expectedQuantity;
    }

    public Timestamp getRealStartTime() {
        return realStartTime;
    }

    public void setRealStartTime(Timestamp realStartTime) {
        this.realStartTime = realStartTime;
    }

    public Timestamp getRealEndTime() {
        return realEndTime;
    }

    public void setRealEndTime(Timestamp realEndTime) {
        this.realEndTime = realEndTime;
    }

    public Long getRealQuantity() {
        return realQuantity;
    }

    public void setRealQuantity(Long realQuantity) {
        this.realQuantity = realQuantity;
    }
}
