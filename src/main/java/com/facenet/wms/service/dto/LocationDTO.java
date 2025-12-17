package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocationDTO {

    private Integer id;
    private String description;
    private Integer status;
    private String locationCode;
    private String locationName;
    private Boolean isLocked;
    private Boolean hasChild;
    private Integer parent;
    private Integer storeId;
    private String locationWarehouseCode;
    private String locationWarehouseName;
    private List<String> warehouseCodeList = new ArrayList<>();
    private String warehouseCode;
    private Double totalPrice;

    @QueryProjection
    public LocationDTO(Integer storeId, Double totalPrice) {
        this.storeId = storeId;
        this.totalPrice = totalPrice;
    }

    @QueryProjection
    public LocationDTO(Integer id, String locationCode, String locationName, String locationWarehouseCode, String locationWarehouseName) {
        this.id = id;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.locationWarehouseCode = locationWarehouseCode;
        this.locationWarehouseName = locationWarehouseName;
    }

    @QueryProjection
    public LocationDTO(Integer id, String locationCode, String locationName) {
        this.id = id;
        this.locationCode = locationCode;
        this.locationName = locationName;
    }
}
