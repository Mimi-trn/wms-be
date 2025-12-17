package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;

public class GdnLocationDTO {

    private String gdnCode;
    private String locationCode;
    private String locationName;
    private Integer packageQuantity;
    private Double itemQuantity;
    private Double exportedQuantity;

    public GdnLocationDTO() {
    }

    @QueryProjection
    public GdnLocationDTO(String gdnCode, String locationCode, String locationName, Integer packageQuantity, Double itemQuantity, Double exportedQuantity) {
        this.gdnCode = gdnCode;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.packageQuantity = packageQuantity;
        this.itemQuantity = itemQuantity;
        this.exportedQuantity = exportedQuantity;
    }

    public Integer getPackageQuantity() {
        return packageQuantity;
    }

    public void setPackageQuantity(Integer packageQuantity) {
        this.packageQuantity = packageQuantity;
    }

    public Double getItemQuantity() {
        return itemQuantity;
    }

    public void setItemQuantity(Double itemQuantity) {
        this.itemQuantity = itemQuantity;
    }

    public String getGdnCode() {
        return gdnCode;
    }

    public void setGdnCode(String gdnCode) {
        this.gdnCode = gdnCode;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public Double getExportedQuantity() {
        return exportedQuantity;
    }

    public void setExportedQuantity(Double exportedQuantity) {
        this.exportedQuantity = exportedQuantity;
    }
}
