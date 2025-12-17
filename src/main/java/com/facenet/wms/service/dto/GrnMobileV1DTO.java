package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GrnMobileV1DTO {
    private Integer id;
    private String grnCode;
    private String importRequestCode;
    private Integer importType;
    private String warehouseCode;
    private String warehouseName;
    private String shipper;
    private Instant createdAt;
    private Instant createdAt2;
    private String createdBy;
    private Instant updatedAt;
    private Instant updatedAt2;
    private String updatedBy;
    private String note;
    private Instant importAt;
    private Instant importAt2;
    private Integer importStatus;
    private List<PackageDTO> packageList;

    //Danh sách
    @QueryProjection
    public GrnMobileV1DTO(
        Integer id,
        String grnCode,
        Integer importType,
        String warehouseCode,
        String warehouseName,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String note,
        Instant importAt
    ) {
        this.id = id;
        this.grnCode = grnCode;
        this.importType = importType;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.note = note;
        this.importAt = importAt;
    }
}
