package com.facenet.wms.web.rest;

import com.facenet.wms.service.ItemService;
import com.facenet.wms.service.PurchaseOrderItemService;
import com.facenet.wms.service.StockHistoryService;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/items")
public class ItemResource {

    @Autowired
    private ItemService itemService;

    @Autowired
    private PurchaseOrderItemService purchaseOrderItemService;

    @Autowired
    StockHistoryService stockService;

    @Transactional
    @PostMapping("/list")
    public CommonResponse getAllItems(@RequestBody PageFilterInput2<ItemGroupDTO> input) {
        return itemService.getAllItems(input);
    }

    @GetMapping("/item-group")
    public ResponseEntity<?> getItemGroups() {
        return itemService.getItemGroupList();
    }

    @GetMapping("/qc-passed")
    public ResponseEntity<?> getQcPassedItemList(@RequestParam(value = "poCode") String poCode) {
        return purchaseOrderItemService.getQcPassedItemList(poCode);
    }

    @GetMapping("/by-po-code")
    public ResponseEntity<?> getListItems(@RequestParam("po_code") String poCode) {
        return purchaseOrderItemService.getListItemsByPoCode(poCode);
    }

    @PostMapping("/new")
    public ResponseEntity<?> createListItems(@RequestBody List<ItemDTO> input) {
        return itemService.createListItems(input);
    }

    @PostMapping("")
    public ResponseEntity<?> updateListItems(@RequestBody List<ItemDTO> input) {
        return itemService.updateListItems(input);
    }

//    @PostMapping("/stock")
//    public ResponseEntity<?> getStockList(@RequestBody PageFilterInput<StockDTO> input) {
//        return stockService.getAllStock(input);
//    }

    @PostMapping("/change-status")
    public ResponseEntity<?> changeStatusToWaitQc(
        @RequestParam("import_request_code") String importRequestCode,
        @RequestBody List<ItemDTO> input
    ) {
        return itemService.changeStatusToWaitQc(importRequestCode, input);
    }

    @PostMapping("/stock/physical/{productCode}/{locationWarehouseCode}")
    public ResponseEntity<?> findStockImportHistoryByPhysicalWarehouse(@PathVariable("productCode") String productCode,
                                            @PathVariable(value = "locationWarehouseCode") String locationWarehouseCode,
                                            @RequestBody PageFilterInput<StockDTO> filterInput) {
        return itemService.findStockImportHistoryByPhysicalWarehouse(filterInput , productCode, locationWarehouseCode);
    }

    @PostMapping("/stock/logical/{productCode}/{warehouseCode}")
    public ResponseEntity<?> findStockImportHistoryByLogicalWarehouse(@PathVariable("productCode") String productCode,
                                                               @PathVariable(value = "warehouseCode") String warehouseCode,
                                                               @RequestBody PageFilterInput<StockDTO> filterInput) {
        return itemService.findStockImportHistoryByLogicalWarehouse(filterInput , productCode, warehouseCode);
    }

    @PostMapping("/coitt")
    public CommonResponse<List<CoittDTO>> getList(@RequestBody PageFilterInput2<CoittDTO> input) {
        return itemService.getProductList(input);
    }

    @PostMapping("/qrcode")
    public ResponseEntity<?> getItemForQrCode(@RequestBody PageFilterInput<ItemDTO> input) {
        return itemService.getItemForQrCode(input);
    }
    @PostMapping("/inventory")
    public CommonResponse getItemForInventory(@RequestBody PageFilterInput<ItemDTO> input) {
        return itemService.getItemForInventory(input);
    }
//    @PostMapping("/itemQuantityList/inventory")
//        public CommonResponse getAllItemQuantityList(@RequestBody PageFilterInput2<CoittDTO> input, @RequestParam Integer warehouseId) {
//        return itemService.getItemInWarehouse(input,warehouseId);
//    }
    @DeleteMapping("/{id}")
    public CommonResponse deleteItem(@PathVariable Integer id) {
        return itemService.deleteItem(id);
    }

    @PutMapping("/update-status")
    public ResponseEntity<?> updateStatusAfterQc (@RequestBody List<ItemDTO> itemDTOList) throws JsonProcessingException {
        return itemService.updateStatusAfterQc(itemDTOList);
    }

    @PostMapping("/export-list")
    public ResponseEntity<?> getStockListForReport(@RequestBody PageFilterInput<StockDTO> filterInput) {
        return itemService.getStockListForReport(filterInput);
    }

    @PostMapping("aps/final-qc")
    public List<ApsMksItemsDTO> getFinalQcQuantity(@RequestBody List<String> productCodeList) {
        return itemService.getFinalQcQuantity(productCodeList);
    }

    @GetMapping("/test/{time}")
    public List<StockDTO> getStockForExport(@PathVariable ("time") Instant time) {
        return stockService.getStockHistory(time);
    }

    @GetMapping("/test/save-history")
    public void getStockForExport() {
        stockService.saveStockHistory();
    }
}
