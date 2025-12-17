package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
public class WmsGdnAllDTO {
    private String exportRequestCode;
    private String gdnCode;
    private Integer exportType;
    private String woCode;
    private String lotId;
    private String lotNumber;
    private Instant createdAt;
    private Instant updatedAt;
    private Integer status;
    private Integer exportStatus;

    @QueryProjection

    public WmsGdnAllDTO(String exportRequestCode, String gdnCode, Integer exportType, String woCode, String lotId, String lotNumber, Instant createdAt, Instant updatedAt, Integer status, Integer exportStatus) {
        this.exportRequestCode = exportRequestCode;
        this.gdnCode = gdnCode;
        this.exportType = exportType;
        this.woCode = woCode;
        this.lotId = lotId;
        this.lotNumber = lotNumber;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status;
        this.exportStatus = exportStatus;
    }
}
