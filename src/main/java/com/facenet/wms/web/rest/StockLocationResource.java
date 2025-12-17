package com.facenet.wms.web.rest;

import com.facenet.wms.service.StockLocationService;
import com.facenet.wms.service.dto.ImportExportReportDTO;
import com.facenet.wms.service.dto.StockLocationDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/stock-location")
@RequiredArgsConstructor
public class StockLocationResource {

    private final StockLocationService stockLocationService;

    @GetMapping("/warehouse-code")
    public ResponseEntity<CommonResponse> listStockByWarehouseCode(@RequestBody PageFilterInput<StockLocationDTO> input) {
        return stockLocationService.listStockByWarehouseCode(input);
    }

    @GetMapping("/hehe")
    public ResponseEntity<CommonResponse> all(@RequestBody PageFilterInput<StockLocationDTO> input) {
        return stockLocationService.getAll(input);
    }

    @PostMapping("/report")
    public ResponseEntity<?> report(@RequestBody PageFilterInput<ImportExportReportDTO> input) {
        return stockLocationService.getImportExportReport(input);
    }

    @PostMapping("/export-report")
    public byte[] exportExcelImportExportReport(@RequestBody PageFilterInput<ImportExportReportDTO> input) {
        return stockLocationService.exportExcelImportExportReport(input);
    }

    @GetMapping("/vendor")
    public ResponseEntity<?> getVendor() {
        return stockLocationService.getVendor();
    }
}
