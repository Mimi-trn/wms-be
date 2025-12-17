package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import jakarta.persistence.*;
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
public class WoMaterialExportDTO {

    private Integer id;
    private String productCode; //Mã hàng
    private String woCode; //Mã LSX
    private String soCode;
    private String itemName; //Tên hàng
    private String description; //Mô tả
    private Integer itemGroup; //loại (nvl, btp): 101, 102
    private String uom; //đơn vị tính
    private Double unexportedQuantity;
    private Double quantity; //số lượng cần xuất
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
    private Double remainQuantity;
    private Double importQuantity;
    private Double exportQuantity;
    private String warehouseCode;
    private String itemCode;
    private Double requestQuantity;
    private Double openQuantity;
    private Double issuedQuantity;
    private String exportRequestCode;
    private List<ExportRequestDTO> exportRequestList;

    @QueryProjection
    public WoMaterialExportDTO(
        Integer id,
        String productCode,
        String woCode,
        String soCode,
        String itemName,
        String description,
        Integer itemGroup,
        Double unexportedQuantity,
        Double quantity,
        String uom,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        String itemCode,
        Double requestQuantity,
        Double openQuantity,
        Double issuedQuantity,
        String warehouseCode
    ) {
        this.id = id;
        this.productCode = productCode;
        this.woCode = woCode;
        this.soCode = soCode;
        this.itemName = itemName;
        this.description = description;
        this.itemGroup = itemGroup;
        this.unexportedQuantity = unexportedQuantity;
        this.quantity = quantity;
        this.uom = uom;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.itemCode = itemCode;
        this.requestQuantity = requestQuantity;
        this.openQuantity = openQuantity;
        this.issuedQuantity = issuedQuantity;
        this.warehouseCode = warehouseCode;
    }

    @QueryProjection
    public WoMaterialExportDTO(String woCode, String exportRequestCode) {
        this.woCode = woCode;
        this.exportRequestCode = exportRequestCode;
    }
}
