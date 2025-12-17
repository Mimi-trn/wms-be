package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExportRequestDTO {

    private Integer exportRequestId;
    private String exportRequestCode;
    private Integer exportType;
    private String warehouseCode;
    //Thông tin xuất kho sản xuất
    private String woCode;
    private Instant startAt;
    private Instant startAt2;
    private Instant endAt;
    private Instant endAt2;
    //*********************
    //Thông tin xuất kho thành phẩm
    private String customerCode;
    private String customerName;
    private String customerAddress;
    private String customerPhone;
    //**********************
    private Integer status;
    private String soCode;
    private List<Integer> statusList;
    private String note;
    private Instant createdAt;
    private Instant createdAt2;
    private String createdBy;
    private Instant updatedAt;
    private Instant updatedAt2;
    private String lotId;
    private Integer lotNumber;
    private String receiverCode;
    private String receiverName;
    private String productCode;
    private String productName;
    private String exportTypeId;

    @QueryProjection
    public ExportRequestDTO(
        Integer exportRequestId,
        String exportRequestCode,
        Integer exportType,
        String warehouseCode,
        String woCode,
        Instant startAt,
        Instant endAt,
        Integer status,
        String note,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String lotId,
        Integer lotNumber,
        String receiverCode,
        String receiverName,
        String soCode,
        String productCode,
        String productName,
        String customerName,
        String exportTypeId
    ) {
        this.exportRequestId = exportRequestId;
        this.exportRequestCode = exportRequestCode;
        this.exportType = exportType;
        this.warehouseCode = warehouseCode;
        this.woCode = woCode;
        this.startAt = startAt;
        this.endAt = endAt;
        this.status = status;
        this.note = note;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.lotId = lotId;
        this.lotNumber = lotNumber;
        this.receiverCode = receiverCode;
        this.receiverName = receiverName;
        this.soCode = soCode;
        this.productCode = productCode;
        this.productName = productName;
        this.customerName = customerName;
        this.exportTypeId = exportTypeId;
    }

    // export request DTO
    @QueryProjection
    public ExportRequestDTO(
        Integer exportRequestId,
        String exportRequestCode,
        Integer exportType,
        String woCode,
        Instant startAt,
        Instant endAt,
        Integer status,
        String note,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String lotId,
        Integer lotNumber,
        String receiverCode,
        String receiverName,
        String soCode,
        String productCode,
        String productName,
        String customerName,
        String exportTypeId
    ) {
        this.exportRequestId = exportRequestId;
        this.exportRequestCode = exportRequestCode;
        this.exportType = exportType;
        this.woCode = woCode;
        this.startAt = startAt;
        this.endAt = endAt;
        this.status = status;
        this.note = note;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.lotId = lotId;
        this.lotNumber = lotNumber;
        this.receiverCode = receiverCode;
        this.receiverName = receiverName;
        this.soCode = soCode;
        this.productCode = productCode;
        this.productName = productName;
        this.customerName = customerName;
        this.exportTypeId = exportTypeId;
    }

    // getAllMaterial
    @QueryProjection
    public ExportRequestDTO(String woCode, String exportRequestCode) {
        this.woCode = woCode;
        this.exportRequestCode = exportRequestCode;
    }
}
