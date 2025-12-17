package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorDTO {
    private String vendorCode;
    private String vendorName;
    private String otherName;
    private String taxCode;
    private String phone;
    private String email;
    private String faxCode;
    private String address;
    private String vendorUnit;
    private String note;

    public VendorDTO() {
    }

    @QueryProjection

    public VendorDTO(String vendorCode, String vendorName, String otherName, String taxCode, String phone, String email, String faxCode, String address, String vendorUnit, String note) {
        this.vendorCode = vendorCode;
        this.vendorName = vendorName;
        this.otherName = otherName;
        this.taxCode = taxCode;
        this.phone = phone;
        this.email = email;
        this.faxCode = faxCode;
        this.address = address;
        this.vendorUnit = vendorUnit;
        this.note = note;
    }
}
