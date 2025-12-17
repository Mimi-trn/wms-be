package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LocationItemTransferDTO {

    private String createdBy;
    private Instant createdAt;
    private Integer transferItemId;
    private String wtrCode; // Mã phiếu chuyển kho
    private String transferRequestCode; // Mã ycck kho
    private String fromWarehouseCode;
    private String fromLocationCode;
    private String fromLocationName;
    private String toWarehouseCode; // Mã kho đích
    private String toLocationCode;
    private String toLocationName;
    private Integer packageQuantity;
    private Double itemQuantity;

    // getWtrDetail
    @QueryProjection
    public LocationItemTransferDTO(
        String fromWarehouseCode,
        String fromLocationCode,
        String fromLocationName,
        String toWarehouseCode,
        String toLocationCode,
        String toLocationName,
        Integer packageQuantity,
        Double itemQuantity
    ) {
        this.fromWarehouseCode = fromWarehouseCode;
        this.fromLocationCode = fromLocationCode;
        this.fromLocationName = fromLocationName;
        this.toWarehouseCode = toWarehouseCode;
        this.toLocationCode = toLocationCode;
        this.toLocationName = toLocationName;
        this.packageQuantity = packageQuantity;
        this.itemQuantity = itemQuantity;
    }
}
