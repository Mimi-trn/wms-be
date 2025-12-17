package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WarehouseDTO {

    private Integer warehouseId;

    private String warehouseCode;

    private String warehouseName;

    private String description;

    private Integer status;

    private Boolean isOpen;

    List<LocationDTO> locationList;

    @QueryProjection
    public WarehouseDTO(
        Integer warehouseId,
        String warehouseCode,
        String warehouseName,
        String description,
        Integer status,
        Boolean isOpen
    ) {
        this.warehouseId = warehouseId;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.description = description;
        this.status = status;
        this.isOpen = isOpen;
    }
}
