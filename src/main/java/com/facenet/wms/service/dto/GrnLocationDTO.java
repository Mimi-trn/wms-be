package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;

public class GrnLocationDTO {
    private String grnCode;
    private String locationCode;
    private String locationName;
    private Integer packageQuantity;
    private Double itemQuantity;
    private Double importedQuantity;

    public GrnLocationDTO() {
    }

    @QueryProjection
    public GrnLocationDTO(String grnCode, String locationCode, String locationName, Integer packageQuantity, Double itemQuantity, Double importedQuantity) {
        this.grnCode = grnCode;
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.packageQuantity = packageQuantity;
        this.itemQuantity = itemQuantity;
        this.importedQuantity = importedQuantity;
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

    public String getGrnCode() {
        return grnCode;
    }

    public void setGrnCode(String grnCode) {
        this.grnCode = grnCode;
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

    public Double getImportedQuantity() {
        return importedQuantity;
    }

    public void setImportedQuantity(Double importedQuantity) {
        this.importedQuantity = importedQuantity;
    }
}
