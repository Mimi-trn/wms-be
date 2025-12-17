package com.facenet.wms.web.rest;

import com.facenet.wms.service.InventoryRequestService;
import com.facenet.wms.service.dto.InventoryRequestDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/inventory-requests")
public class InventoryRequestResource {
    @Autowired
    InventoryRequestService inventoryRequestService;
    @PreAuthorize("hasAnyAuthority('wms_inventory-audit-request_create','wms_inventory-audit-request_draft', 'FCIM_ADMIN')")
    @PostMapping("/new")
    public CommonResponse createInventoryRequest(@RequestBody InventoryRequestDTO inventoryRequestDTO) {
        return inventoryRequestService.createInventoryRequest(inventoryRequestDTO);
    }
    @PreAuthorize("hasAnyAuthority('wms_inventory-audit-request_view', 'FCIM_ADMIN')")
    @PostMapping("/search")
    public CommonResponse search(@RequestBody PageFilterInput<InventoryRequestDTO> input) {
        return inventoryRequestService.getAll(input);
    }
    @PreAuthorize("hasAnyAuthority('wms_inventory-audit-request_approve','wms_inventory-audit-request_send-approve','wms_inventory-audit-request_update', 'FCIM_ADMIN')")
    @PutMapping("/update")
    public CommonResponse update(@RequestBody InventoryRequestDTO inventoryRequestDTO) {
        return inventoryRequestService.updateInventoryRequest(inventoryRequestDTO);
    }
    @PreAuthorize("hasAnyAuthority('wms_inventory-audit-request_view', 'FCIM_ADMIN')")
    @DeleteMapping("/{id}")
    public CommonResponse delete(@PathVariable Integer id) {
        return inventoryRequestService.deleteInventoryRequest(id);
    }
    @PutMapping("/status/{status}")
    public CommonResponse changeStatus(@PathVariable("status") Integer status, @RequestBody InventoryRequestDTO inventoryRequestDTO) {
        return inventoryRequestService.changeStatus(status, inventoryRequestDTO);
    }
}
