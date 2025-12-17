package com.facenet.wms.web.rest;

import com.facenet.wms.service.PurchaseOrderService;
import com.facenet.wms.service.dto.custom.SearchPODTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PurchaseOrderRequest;
import java.io.IOException;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(path = "/api/purchase-order")
public class PurchaseOrderResource {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @PreAuthorize("hasAnyAuthority('wms_po_view', 'FCIM_ADMIN')")
    @PostMapping("")
    public ResponseEntity<?> getListPurchaseOrder(@RequestBody PageFilterInput<SearchPODTO> input) {
        return purchaseOrderService.getListPurchaseOrder(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_po_create', 'FCIM_ADMIN')")
    @PostMapping("/new")
    public ResponseEntity<?> createPurchaseOrder(@RequestBody PurchaseOrderRequest input) throws JsonProcessingException {
        return purchaseOrderService.createPurchaseOrder(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_po_update', 'FCIM_ADMIN')")
    @PutMapping("")
    public ResponseEntity<?> updatePurchaseOrder(@RequestBody PurchaseOrderRequest purchaseOrderRequest) throws JsonProcessingException {
        return purchaseOrderService.updatePurchaseOrder(purchaseOrderRequest);
    }

    @PostMapping("/import")
    public ResponseEntity<?> importExcel(@RequestPart("fileData") MultipartFile input) throws IOException {
        return purchaseOrderService.importExcel(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_po_view', 'FCIM_ADMIN')")
    @GetMapping("/detail")
    public ResponseEntity<?> getPurchaseOrderDetail(
        @RequestParam(value = "poCode") String poCode,
        @RequestParam(value = "qc-passed", required = false, defaultValue = "false") Boolean qcPassed
    ) {
        return purchaseOrderService.getPurchaseOrderDetail(poCode, qcPassed);
    }

    @PreAuthorize("hasAnyAuthority('wms_po_view', 'FCIM_ADMIN')")
    @GetMapping("")
    public ResponseEntity<?> getListPurchaseOrderOpen() {
        return purchaseOrderService.getAllPurchaseOrderOpen();
    }

    @PostMapping("/available")
    public ResponseEntity<?> getListPoOpenForImportRequest(@RequestBody PageFilterInput<SearchPODTO> input) {
        return purchaseOrderService.getPoOpenForImportRequest(input);
    }
}
