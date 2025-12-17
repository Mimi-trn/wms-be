package com.facenet.wms.service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockReportFilter {
    private List<String> productList;
    private List<String> locationWarehouseList;
    private Instant startDate;
    private Instant endDate;
}
