package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ItemTransferDTO {

    private Integer id;
    private String transferRequestCode;
    private String transferCode; // Mã chuyển hàng
    private String itemCode; // Mã hàng hóa
    private String itemName; // Tên hàng hóa
    private String fromWarehouseCode; // Mã kho xuất
    private String toWarehouseCode; // Mã kho nhập
    private String uom; // Đơn vị tính
    private Double requestQuantity; // Số lượng yêu cầu chuyển
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;
    private Boolean isActive;
    private String wtrCode;
    private Double openQuantity;
    private Double transferedQuantity;
    private Double actualQuantity;
    private List<LocationItemTransferDTO> formLocationItemTransferDTO;
    private List<LocationItemTransferDTO> toLocationItemTransferDTO;

    // getTransferRequestDetail
    @QueryProjection
    public ItemTransferDTO(
        Integer id,
        String itemCode,
        String itemName,
        String fromWarehouseCode,
        String toWarehouseCode,
        String uom,
        Double requestQuantity,
        Double openQuantity,
        Double transferedQuantity,
        Double actualQuantity
    ) {
        this.id = id;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.fromWarehouseCode = fromWarehouseCode;
        this.toWarehouseCode = toWarehouseCode;
        this.uom = uom;
        this.requestQuantity = requestQuantity;
        this.openQuantity = openQuantity;
        this.transferedQuantity = transferedQuantity;
        this.actualQuantity = actualQuantity;
    }
}
