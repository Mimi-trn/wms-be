package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WoProductExportDTO {
    private Integer id;
    private String productCode;
    private String woCode;
    private String soCode;
    private String itemName;
    private String description;
    private Integer itemGroup;
    private String uom;
    private Double quantity;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
    private Instant startAt;
    private Instant startAt2;
    private Instant endAt;
    private Instant endAt2;
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private Boolean isExport;
    private Double remainQuantity;
    private Double completedQuantity;
    private Double importQuantity;
    private Double exportQuantity;
    private String warehouseCode;

    @QueryProjection
    public WoProductExportDTO (
        Integer id,
        String productCode,
        String woCode,
        String soCode,
        String itemName,
        String description,
        Integer itemGroup,
        Double quantity,
        String uom,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        Instant startAt,
        Instant endAt,
        Instant deliveryAt,
        Boolean isExport
    ) {
        this.id = id;
        this.productCode = productCode;
        this.woCode = woCode;
        this.soCode = soCode;
        this.itemName = itemName;
        this.description = description;
        this.itemGroup = itemGroup;
        this.quantity = quantity;
        this.uom = uom;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.startAt = startAt;
        this.endAt = endAt;
        this.deliveryAt = deliveryAt;
        this.isExport = isExport;
    }
}
