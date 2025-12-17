package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.StockAtDashboardDTO;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.StockLocationDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.StockReportFilter;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StockCustomRepositorty {
    Page<StockDTO> getStockByLogicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable);
    Page<StockAtDashboardDTO> getStockForDashboard(PageFilterInput<StockAtDashboardDTO> input, Pageable pageable);
    List<StockDTO> getStockListByLocationWarehouseAndProductCode(String productCode);
    //Api trả về cho các hệ thống khác
    Page<StockDTO> getStockListByProductCode(PageFilterInput<StockDTO> input, Pageable pageable);
    Double getRemainQuantityByProductCode(String productCode, String warehouseCode);
    Double getStockQuantityByProductCode(String itemCode, String warehouseCode);
    List<StockDTO> getStockReportMkv(StockReportFilter stockReportFilter);
    List<StockDTO> getRemainList();
    Page<StockDTO> getAllStockByPhysicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable);
    Map<String, Double> getExportMapForReport(
        Instant startDate,
        Instant endDate,
        List<String> productList,
        List<String> locationWarehouseList
    );
    Map<String, Double> getImportMapForReport(
        Instant startDate,
        Instant endDate,
        List<String> productList,
        List<String> locationWarehouseList
    );
    Map<String, Double> getAllStockByPhysicalWarehouseForReport(List<String> productCodeList, List<String> locationWarehouseList);

    List<StockDTO> getStockHistoryForReport(
        Instant startDate,
        Instant endDate,
        List<String> productCodeList,
        List<String> locationWarehouseList
    );

    Map<String, Double> getStockHistoryLastPeriodForReport(
        Instant endDate,
        List<String> productCodeList,
        List<String> locationWarehouseList
    );

    Page<StockLocationDTO> getAllV2(PageFilterInput<StockLocationDTO> input, Pageable pageable);

    Page<StockLocationDTO> getAllByWarehouseCode(PageFilterInput<StockLocationDTO> input, Pageable pageable);
}
