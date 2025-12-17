package com.facenet.wms.service.dto;

import java.time.Instant;

public class ImportExportReportDTO {

    private Instant startDate;
    private Instant endDate;
    private String itemCode;
    private String itemName;
    private String uom;
    private String itemType;
    private String vendorCode;
    private String vendorName;
    private Double totalPoQuantity;
    private Double totalImportPoQuantity;
    private Instant date;

    public ImportExportReportDTO() {
    }

    public ImportExportReportDTO(String itemCode, String itemName, String uom, String itemType) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.uom = uom;
        this.itemType = itemType;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public Instant getDate() {
        return date;
    }

    public void setDate(Instant date) {
        this.date = date;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public Double getTotalPoQuantity() {
        return totalPoQuantity;
    }

    public void setTotalPoQuantity(Double totalPoQuantity) {
        this.totalPoQuantity = totalPoQuantity;
    }

    public Double getTotalImportPoQuantity() {
        return totalImportPoQuantity;
    }

    public void setTotalImportPoQuantity(Double totalImportPoQuantity) {
        this.totalImportPoQuantity = totalImportPoQuantity;
    }

    public String getVendorCode() {
        return vendorCode;
    }

    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
    }
}
