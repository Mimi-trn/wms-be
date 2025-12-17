package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EmployeeDTO {
    private Integer employeeId;

    private String employeeCode;

    private String receiverCode;

    private String employeeName;

    private String receiverName;

    private String teamGroup;

    private Integer teamGroupId;

    private String teamGroupCode;

    private String employeePhone;

    private String employeeEmail;

    private String employeeNote;

    private Integer employeeStatus;

    private String employeeAddress;

    private Integer employeePosition;

    @QueryProjection
    public EmployeeDTO(Integer employeeId, String employeeCode, String employeeName, String teamGroup, String employeePhone, String employeeEmail, String employeeNote, Integer employeeStatus) {
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.employeeName = employeeName;
        this.teamGroup = teamGroup;
        this.employeePhone = employeePhone;
        this.employeeEmail = employeeEmail;
        this.employeeNote = employeeNote;
        this.employeeStatus = employeeStatus;
    }
    @QueryProjection
    public EmployeeDTO(Integer employeeId, String employeeCode, String employeeName, String employeePhone, String employeeEmail, String employeeNote, Integer employeeStatus, String employeeAddress, Integer employeePosition) {
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.employeeName = employeeName;
        this.employeePhone = employeePhone;
        this.employeeEmail = employeeEmail;
        this.employeeNote = employeeNote;
        this.employeeStatus = employeeStatus;
        this.employeeAddress = employeeAddress;
        this.employeePosition = employeePosition;
    }

    @QueryProjection
    public EmployeeDTO(Integer employeeId, String receiverCode, String receiverName, String teamGroup, Integer teamGroupId, String teamGroupCode, String employeePhone, String employeeEmail, Integer employeeStatus) {
        this.employeeId = employeeId;
        this.receiverCode = receiverCode;
        this.receiverName = receiverName;
        this.teamGroup = teamGroup;
        this.teamGroupId = teamGroupId;
        this.teamGroupCode = teamGroupCode;
        this.employeePhone = employeePhone;
        this.employeeEmail = employeeEmail;
        this.employeeStatus = employeeStatus;
    }
}
