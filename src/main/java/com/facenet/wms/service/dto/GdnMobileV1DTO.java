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
public class GdnMobileV1DTO {
    private Integer id;
    private String gdnCode;
    private String exportRequestCode;
    private Integer exportType;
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
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private Integer exportStatus;
    private List<PackageDTO> packageList;
    private List<ExportItemLocationPackageDTO> exportItemLocationPackageDTOList;
    private Long exportItemLocationPackageDTOListCount;
    //Danh sách
    @QueryProjection
    public GdnMobileV1DTO(
        Integer id,
        String gdnCode,
        Integer exportType,
        String warehouseCode,
        String warehouseName,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String note,
        Instant deliveryAt
    ) {
        this.id = id;
        this.gdnCode = gdnCode;
        this.exportType = exportType;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.note = note;
        this.deliveryAt = deliveryAt;
    }
}
