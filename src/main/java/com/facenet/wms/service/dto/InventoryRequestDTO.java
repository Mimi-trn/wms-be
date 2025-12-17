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
public class InventoryRequestDTO {
    private Integer id;
    private String inventoryRequestCode;
    private Integer warehouseId; // kho vật lý
    private String warehouseCode;
    private String warehouseName;
    private Integer inventoryType;
    private Integer requesterId;
    private String requesterName;
    private Instant requestAt;
    private Instant requestAt2;
    private String refusalReason;
    private String recallReason;
    private String content;
    private Integer status;
    private Instant createdAt;
    private Instant createdAt2;
    private Instant updatedAt;
    private Instant updatedAt2;
    private List<InventoryRequestItemDTO> itemList = new ArrayList<>();

    @QueryProjection
    public InventoryRequestDTO(Integer id, String inventoryRequestCode, Integer warehouseId, String warehouseCode, String warehouseName, Integer inventoryType, String requesterName, Instant requestAt, String refusalReason, String recallReason, String content, Integer status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.inventoryRequestCode = inventoryRequestCode;
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.inventoryType = inventoryType;
        this.requesterName = requesterName;
        this.requestAt = requestAt;
        this.refusalReason = refusalReason;
        this.recallReason = recallReason;
        this.content = content;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    @QueryProjection
    public InventoryRequestDTO(Integer id, String inventoryRequestCode, Integer warehouseId, String warehouseCode, String warehouseName, Integer inventoryType, Integer requesterId, String requesterName, Instant requestAt, String refusalReason, String recallReason, String content, Integer status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.inventoryRequestCode = inventoryRequestCode;
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.inventoryType = inventoryType;
        this.requesterId = requesterId;
        this.requesterName = requesterName;
        this.requestAt = requestAt;
        this.refusalReason = refusalReason;
        this.recallReason = recallReason;
        this.content = content;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
