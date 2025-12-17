package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QmsPqcRequestExportDTO {
    private Integer id;
    private String requestId;
    private String requestUser;
    private Timestamp requestTime;
    private Integer requestTotal;
    private String receiver;
    private String exporter;
    private Timestamp exportTime;
    private String soCode;
    private String productionCode;
    private Timestamp createdAt;
    private String createdBy;
    private Timestamp updatedAt;
    private String updatedBy;
    private Integer status;
    private Integer isActive;
}
