package com.facenet.wms.service.dto;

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
public class OwtrDTO {

    private Integer docEntry;
    private String transferCode;
    private String transferRequestCode;
    private String fromWhsName;
    private String toWhsName;
    private String bplName;
    private Boolean isActive;
    private Instant updatedAt;
    private Instant createdAt;
    private Instant docDate;
    private Integer docNum;
    private Integer wtrType;
    private String wtrTypeId;
    private String sender;
    private String note;
    private String fromWhsCode;
    private String toWhsCode;

    private List<OwtrItemDTO> items;

    @QueryProjection
    public OwtrDTO(
        String transferCode,
        String transferRequestCode,
        String fromWhsName,
        String toWhsName,
        String bplName,
        Instant docDate,
        Integer docNum,
        Boolean isActive,
        Instant updatedAt,
        Instant createdAt,
        String fromWhsCode,
        String toWhsCode
    ) {
        this.transferCode = transferCode;
        this.transferRequestCode = transferRequestCode;
        this.fromWhsName = fromWhsName;
        this.toWhsName = toWhsName;
        this.bplName = bplName;
        this.docDate = docDate;
        this.docNum = docNum;
        this.isActive = isActive;
        this.updatedAt = updatedAt;
        this.createdAt = createdAt;
        this.fromWhsCode = fromWhsCode;
        this.toWhsCode = toWhsCode;
    }

    // phiếu chuyển kho
    @QueryProjection
    public OwtrDTO(
        Integer docEntry,
        String transferCode,
        String transferRequestCode,
        Instant createdAt,
        Instant updatedAt,
        Instant docDate,
        Boolean isActive,
        Integer wtrType,
        String wtrTypeId,
        String sender,
        String note,
        String fromWhsCode,
        String toWhsCode
    ) {
        this.docEntry = docEntry;
        this.transferCode = transferCode;
        this.transferRequestCode = transferRequestCode;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.docDate = docDate;
        this.isActive = isActive;
        this.wtrType = wtrType;
        this.wtrTypeId = wtrTypeId;
        this.sender = sender;
        this.note = note;
        this.fromWhsCode = fromWhsCode;
        this.toWhsCode = toWhsCode;
    }
}
