package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LocationExportItemDTO {

    private Integer id;
    private Integer exportItemId;
    private String warehouseCode;
    private String locationCode;
    private String locationName;
    private Double itemQuantity;
    private Integer packageQuantity;

    @QueryProjection
    public LocationExportItemDTO(Integer id, Integer exportItemId, String warehouseCode, String locationCode, String locationName, Double itemQuantity, Integer packageQuantity) {
        this.id = id;
        this.exportItemId = exportItemId;
        this.warehouseCode = warehouseCode;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.itemQuantity = itemQuantity;
        this.packageQuantity = packageQuantity;
    }

}
