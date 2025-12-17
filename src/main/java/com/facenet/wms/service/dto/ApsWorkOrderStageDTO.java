package com.facenet.wms.service.dto;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

public class ApsWorkOrderStageDTO implements Serializable {
    private Long id;
    private String woCode;
    private Integer stepOrder;
    private String stageCode;
    private String stageName;
    private Integer format;
    private Timestamp expectedStartTime;
    private Timestamp expectedEndTime;
    private Long expectedQuantity;
    private Long completedQuantity;
    private Float completedRate;
    private Float errorRate;
    private Integer status;
    private List<ApsAssignEmployeeStageDTO> assignEmployeeList;
    private List<ApsAssignMachineStageDTO> assignMachineList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWoCode() {
        return woCode;
    }

    public void setWoCode(String woCode) {
        this.woCode = woCode;
    }

    public Integer getStepOrder() {
        return stepOrder;
    }

    public void setStepOrder(Integer stepOrder) {
        this.stepOrder = stepOrder;
    }

    public String getStageCode() {
        return stageCode;
    }

    public void setStageCode(String stageCode) {
        this.stageCode = stageCode;
    }

    public String getStageName() {
        return stageName;
    }

    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    public Integer getFormat() {
        return format;
    }

    public void setFormat(Integer format) {
        this.format = format;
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

    public Long getCompletedQuantity() {
        return completedQuantity;
    }

    public void setCompletedQuantity(Long completedQuantity) {
        this.completedQuantity = completedQuantity;
    }

    public Float getErrorRate() {
        return errorRate;
    }

    public void setErrorRate(Float errorRate) {
        this.errorRate = errorRate;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<ApsAssignEmployeeStageDTO> getAssignEmployeeList() {
        return assignEmployeeList;
    }

    public void setAssignEmployeeList(List<ApsAssignEmployeeStageDTO> assignEmployeeList) {
        this.assignEmployeeList = assignEmployeeList;
    }

    public List<ApsAssignMachineStageDTO> getAssignMachineList() {
        return assignMachineList;
    }

    public void setAssignMachineList(List<ApsAssignMachineStageDTO> assignMachineList) {
        this.assignMachineList = assignMachineList;
    }

    public Float getCompletedRate() {
        return completedRate;
    }

    public void setCompletedRate(Float completedRate) {
        this.completedRate = completedRate;
    }
}
