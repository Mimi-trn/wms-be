package com.facenet.wms.service.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockLocationRequest {

    private String warehouseCode;
    private String itemCode;
}
