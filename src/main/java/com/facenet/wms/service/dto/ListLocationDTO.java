package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ListLocationDTO {

    private Integer id;
    private String itemCode;
    private String itemName;
    private String locationCode;
    private String locationName;
    private String uom;
    private Double stockLocationQuantity;
}
