package com.facenet.wms.service.dto;

import java.io.Serializable;
import java.sql.Timestamp;

public class ApsAssignMachineStageDTO implements Serializable {
    private Long id;
    private Long woStageId;
    private String machineCode;
    private String machineName;
    private Integer machineStatus;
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

    public Long getWoStageId() {
        return woStageId;
    }

    public void setWoStageId(Long woStageId) {
        this.woStageId = woStageId;
    }

    public String getMachineCode() {
        return machineCode;
    }

    public void setMachineCode(String machineCode) {
        this.machineCode = machineCode;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public Integer getMachineStatus() {
        return machineStatus;
    }

    public void setMachineStatus(Integer machineStatus) {
        this.machineStatus = machineStatus;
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
