package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VendorCoittDTO {
    private String vendorCode;
    private String itemCode;
    private String vendorName;
    private String otherName;
    private String email;
    private String address;
}
