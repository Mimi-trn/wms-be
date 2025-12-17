package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequestDTO {

    private Integer id;
    private Integer docNum;
    private Boolean isActive;
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS", timezone = "Asia/Ho_Chi_Minh")
    private Instant createdAt;

    private String updatedBy;
    private Instant updatedAt;
    private String wtrCode;
    private String transferRequestCode;
    private String fromWarehouseCode;
    private String bplName;
    private String toWarehouseCode;
    private Instant docDate;
    private String sender;
    private String receiver;
    private String note;
    private Integer wtrType;
    private String wtrTypeId; // Mô tả
    private Integer docEntry;
    private Integer lineNum;
    private Instant transferDate;
    private Instant receivedDate;
    private Integer status;

    public TransferRequestDTO(
        Integer id,
        String transferRequestCode,
        Instant createdAt,
        String sender,
        String note,
        Integer wtrType,
        String wtrTypeId
    ) {
        this.id = id;
        this.transferRequestCode = transferRequestCode;
        this.createdAt = createdAt;
        this.sender = sender;
        this.note = note;
        this.wtrType = wtrType;
        this.wtrTypeId = wtrTypeId;
    }

    private List<ItemTransferDTO> itemTransferList;

    // chi tiết yêu cầu chuyển kho
    // getAllTransferRequests
    @QueryProjection
    public TransferRequestDTO(
        Integer id,
        Boolean isActive,
        String createdBy,
        Instant createdAt,
        String updatedBy,
        Instant updatedAt,
        String transferRequestCode,
        String fromWarehouseCode,
        String toWarehouseCode,
        String sender,
        String receiver,
        String note,
        Integer wtrType,
        String wtrTypeId,
        Instant transferDate,
        Instant receivedDate,
        Integer status
    ) {
        this.id = id;
        this.isActive = isActive;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
        this.transferRequestCode = transferRequestCode;
        this.fromWarehouseCode = fromWarehouseCode;
        this.toWarehouseCode = toWarehouseCode;
        this.sender = sender;
        this.receiver = receiver;
        this.note = note;
        this.wtrType = wtrType;
        this.wtrTypeId = wtrTypeId;
        this.transferDate = transferDate;
        this.receivedDate = receivedDate;
        this.status = status;
    }
}
