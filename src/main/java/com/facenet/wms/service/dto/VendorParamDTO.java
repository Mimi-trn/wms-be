package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VendorParamDTO {
    private String productCode;
    private String vendorCode;
    private String paramValue;
    private Double exchangeRate;

    public Boolean IsValid() {
        return !StringUtils.isEmpty(this.vendorCode)
            && !StringUtils.isEmpty(this.productCode);
    }
}
