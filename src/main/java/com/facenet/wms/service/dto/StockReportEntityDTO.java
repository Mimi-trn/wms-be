package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockReportEntityDTO {

    private Instant startDate;
    private Instant endDate;
    private List<Integer> itemGroupId;
    private String warehouseCode;
    private String itemCode;
    private String itemName;
    private Double inQuantity;
    private Double outQuantity;
    private String itemGroupName;
    private Instant docDate;
    private Double openingStock;
    private Double closingStock;
}
