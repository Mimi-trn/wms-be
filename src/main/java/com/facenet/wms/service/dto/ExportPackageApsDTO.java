package com.facenet.wms.service.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
public class ExportPackageApsDTO {
    private String productCode; //Mã hàng hóa
    private Integer locationId;
}
