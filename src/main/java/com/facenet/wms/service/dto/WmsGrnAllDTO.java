package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
public class WmsGrnAllDTO {
    private String grnCode;
    private String importRequestCode;
    private Integer importType;
    private String warehouseCode;
    private String woCode;
    private Integer status;
    private Instant createdAt;
    private Instant updatedAt;
    private Integer importStatus;

    @QueryProjection
    public WmsGrnAllDTO(String grnCode, String importRequestCode, Integer importType, String warehouseCode, String woCode, Integer status, Instant createdAt, Instant updatedAt, Integer importStatus) {
        this.grnCode = grnCode;
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        this.warehouseCode = warehouseCode;
        this.woCode = woCode;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.importStatus = importStatus;
    }
}
