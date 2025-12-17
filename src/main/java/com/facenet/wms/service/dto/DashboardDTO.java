package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DashboardDTO {
    private Integer importRequest;
    private Integer exportRequest;
    private Integer grn; // phiếu nhập kho
    private Integer gdn; // phiếu xuất kho
    private List<StockDTO> failGoodsList;
    private List<LocationDTO> totalPriceList;
}
