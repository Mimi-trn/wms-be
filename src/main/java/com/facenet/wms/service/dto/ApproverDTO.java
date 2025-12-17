package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApproverDTO {
    private Integer employeeId;
    private String employeeCode;
    private String username;
    private String employeeName;
    private String employeePhone;
    private String employeeEmail;
    private String employeeNote;
    private Boolean employeeStatus;
    private Integer teamGroupId;
}
