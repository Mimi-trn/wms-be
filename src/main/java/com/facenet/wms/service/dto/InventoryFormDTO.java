package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryFormDTO {
    private Integer id;
    private String inventoryFormCode;
    private Integer inventoryType;
    private String requesterName;
    private Instant requestAt;
    private Instant requestAt2;
    private Integer warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private String refusalReason;
    private String content;
    private String recallReason;
    private Boolean isProcessed;
    private String conclusion;
    private Integer status;
    private String createdBy;
    private Instant createdAt;
    private Instant createdAt2;
    private Instant updatedAt;
    private Instant updatedAt2;
    private List<EmployeeDTOV2> participants = new ArrayList<>();
    private List<InventoryFormItemDTO> itemList = new ArrayList<>();

    @QueryProjection
    public InventoryFormDTO(Integer id, String inventoryFormCode, Integer inventoryType, String requesterName, Instant requestAt, String warehouseName, String content, String refusalReason, String recallReason, Boolean isProcessed, String conclusion, Integer status, String createdBy, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.inventoryFormCode = inventoryFormCode;
        this.inventoryType = inventoryType;
        this.requesterName = requesterName;
        this.requestAt = requestAt;
        this.warehouseName = warehouseName;
        this.content = content;
        this.refusalReason = refusalReason;
        this.recallReason = recallReason;
        this.isProcessed = isProcessed;
        this.conclusion = conclusion;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public InventoryFormDTO(Integer id, String inventoryFormCode, Integer inventoryRequestId, String inventoryRequestCode, Integer warehouseId, String warehouseCode) {
        this.id = id;
        this.inventoryFormCode = inventoryFormCode;
        this.warehouseCode = warehouseCode;
        this.warehouseId = warehouseId;
    }
}
