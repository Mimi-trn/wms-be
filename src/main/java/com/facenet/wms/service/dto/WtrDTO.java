package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
//@JsonInclude(JsonInclude.Include.NON_NULL)
public class WtrDTO {

    private Integer id;
    private Integer docNum;
    private Boolean isActive;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;
    private String wtrCode;
    private String transferRequestCode;
    private String fromWarehouseCode;
    private String toWarehouseCode;
    private String bplName;
    private Instant docDate;
    private String sender;
    private String receiver;
    private String note;
    private Integer wtrType;
    private String wtrTypeId; // Mô tả
    private Integer docEntry;
    private Integer lineNum;
    private Integer status;
    private Instant transferDate;
    private Instant receivedDate;
    private Instant receiveDate;
    private Instant postDate;

    // getWtrDetail
    // getAll
    @QueryProjection
    public WtrDTO(
        Integer id,
        String wtrCode,
        String transferRequestCode,
        String note,
        String wtrTypeId,
        String fromWarehouseCode,
        String toWarehouseCode,
        String sender,
        String receiver,
        Integer status,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        Instant transferDate,
        Instant receiveDate,
        Instant receivedDate,
        String bplName,
        Instant postDate,
        Instant docDate
    ) {
        this.id = id;
        this.wtrCode = wtrCode;
        this.transferRequestCode = transferRequestCode;
        this.note = note;
        this.wtrTypeId = wtrTypeId;
        this.fromWarehouseCode = fromWarehouseCode;
        this.toWarehouseCode = toWarehouseCode;
        this.sender = sender;
        this.receiver = receiver;
        this.status = status;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.transferDate = transferDate;
        this.receiveDate = receiveDate;
        this.receivedDate = receivedDate;
        this.bplName = bplName;
        this.postDate = postDate;
        this.docDate = docDate;
    }
}
