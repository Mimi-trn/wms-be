package com.facenet.wms.web.rest;

import com.facenet.wms.service.MDMService;
import com.facenet.wms.service.StockService;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.StockLocationDTO;
import com.facenet.wms.service.dto.StockReportEntityDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.StockLocationRequest;
import com.facenet.wms.service.dto.request.StockReportFilter;
import com.facenet.wms.service.dto.response.CommonResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping(path = "/api/stock")
public class StockResource {

    @Autowired
    private StockService stockService;

    @Autowired
    private MDMService mdmService;

    @PostMapping("")
    public ResponseEntity<?> getStockList(@RequestBody PageFilterInput<StockDTO> input) {
        return ResponseEntity.status(HttpStatus.OK).body(stockService.getStockByLogicalWarehouse(input));
    }

    @GetMapping("/detail/{productCode}")
    public ResponseEntity<?> getPhysicalStockDetail(@PathVariable String productCode) {
        return stockService.getPhysicalStockDetailByProductCode(productCode);
    }

    @PostMapping("/product")
    public ResponseEntity<?> getStockListByProductCode(@RequestBody PageFilterInput<StockDTO> input) {
        return stockService.getStockListByProductCode(input);
    }

    @PostMapping("/other-system")
    public ResponseEntity<?> getStockListByProductCodeOtherSystem(@RequestBody PageFilterInput<StockDTO> input) {
        return mdmService.getStockListByProductCode(input);
    }

    @PostMapping("/export-excel")
    public ResponseEntity<?> getStockReportMkv(@RequestBody StockReportFilter stockReportFilter) {
        return stockService.getStockReportMkv(stockReportFilter);
    }

    @PostMapping("/physical")
    public ResponseEntity<?> getAllStockByPhysicalWarehouse(@RequestBody PageFilterInput<StockDTO> input) {
        return ResponseEntity.status(HttpStatus.OK).body(stockService.getAllStockByPhysicalWarehouse(input));
    }

    @PostMapping("/export-excel/import-export")
    public ResponseEntity<?> getStockImportExportForReport(@RequestBody StockDTO stockDTO) {
        return stockService.getStockImportExportReport(stockDTO);
    }

    @PostMapping("/export-excel/stock")
    public ResponseEntity<?> getStockListForReport(@RequestBody StockDTO stockDTO) {
        return stockService.getStockListForReport(stockDTO);
    }

    @PostMapping("/export-excel/stock-exists")
    public ResponseEntity<?> getStockExistForReport(@RequestBody StockReportEntityDTO stockReportEntityDTO) {
        return stockService.getStockExistsReport(stockReportEntityDTO);
    }

    @PostMapping("/location_stock")
    public CommonResponse<?> getStockListByLocation(@RequestBody StockLocationRequest input) {
        return stockService.getStocklocation(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_stock_view', 'FCIM_ADMIN')")
    @PostMapping("/v2")
    public ResponseEntity<CommonResponse> listStock(@RequestBody PageFilterInput<StockLocationDTO> input) {
        return stockService.getAllV2(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_stock_view', 'FCIM_ADMIN')")
    @PostMapping("/v3")
    public ResponseEntity<CommonResponse> listStockV3(@RequestBody PageFilterInput<StockLocationDTO> input) {
        return stockService.getAllV3(input);
    }

    @GetMapping("/warehouse-code")
    public ResponseEntity<CommonResponse> listStockByWarehouseCode(@RequestBody PageFilterInput<StockLocationDTO> input) {
        return stockService.listStockByWarehouseCode(input);
    }
}
