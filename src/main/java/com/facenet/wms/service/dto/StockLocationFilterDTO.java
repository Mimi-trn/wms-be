package com.facenet.wms.service.dto;

import lombok.Data;

@Data
public class StockLocationFilterDTO {
    private String itemCode;
    private String warehouseCode;
    private Double stockLocationQuantity;
}
