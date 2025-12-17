package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardWarningDTO {
    private String warningCode;
    private String warningTime;
    private String message;
    private Boolean isRead;
    private Integer type;
}
