package com.facenet.wms.web.rest;

import com.facenet.wms.repository.ItemRepository;
import com.facenet.wms.service.ItemExportService;
import com.facenet.wms.service.WoMaterialExportService;
import com.facenet.wms.service.WoProductExportService;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.ExportItemListRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/item-export")
public class ItemExportResource {

    @Autowired
    private ItemExportService itemExportService;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private WoProductExportService woProductExportService;

    @Autowired
    private WoMaterialExportService woMaterialExportService;

    @PostMapping("/new/product")
    public ResponseEntity<?> createProductList(@RequestBody List<WoProductExportDTO> productExportDTOList) {
        return woProductExportService.createProductList(productExportDTOList);
    }

    @PostMapping("/new/material")
    public ResponseEntity<?> createMaterialList(@RequestBody List<WoMaterialExportDTO> woMaterialExportDTOList) {
        woMaterialExportService.createMaterialList(woMaterialExportDTOList);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Thêm mới hàng hóa xuất thành công"));
    }

    @PostMapping("/product")
    public ResponseEntity<?> getProduct(@RequestBody PageFilterInput<WorkOrderDTO> filterInput) {
        return woProductExportService.getListProductExport(filterInput);
    }

    @PostMapping("/material")
    public ResponseEntity<?> getBomMaterial(@RequestBody PageFilterInput<WorkOrderItemDTO> filterInput) {
        return woMaterialExportService.getListBomMaterialExport(filterInput);
    }

    @PostMapping("/issue-wo")
    public ResponseEntity<?> issueWoFromAps(@RequestBody ExportItemListRequest exportItemListRequest) throws JsonProcessingException {
        return itemExportService.addItemExportListFromAps(exportItemListRequest);
    }

    @PostMapping("/product/post-production")
    public ResponseEntity<?> updatePostProduction(@RequestBody List<WoProductExportDTO> productExportDTOList) {
        return woProductExportService.updateCompleteQuantity(productExportDTOList);
    }

    @PostMapping("/stock/physical/{productCode}/{locationWarehouseCode}")
    public ResponseEntity<?> getStockDetailByPhysicalWarehouse(@PathVariable("productCode") String productCode,
                                            @PathVariable(value = "locationWarehouseCode") String locationWarehouseCode,
                                            @RequestBody PageFilterInput<StockDTO> filterInput) {
        return itemExportService.getStockDetailByPhysicalWarehouse(filterInput , productCode, locationWarehouseCode);
    }

    @PostMapping("/stock/logical/{productCode}/{warehouseCode}")
    public ResponseEntity<?> getStockDetailByLogicalWarehouse(@PathVariable("productCode") String productCode,
                                            @PathVariable(value = "warehouseCode") String warehouseCode,
                                            @RequestBody PageFilterInput<StockDTO> filterInput) {
        return itemExportService.getStockDetailByLogicalWarehouse(filterInput , productCode, warehouseCode);
    }
}
