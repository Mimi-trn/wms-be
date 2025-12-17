package com.facenet.wms.web.rest;

import com.facenet.wms.service.InventoryFormService;
import com.facenet.wms.service.dto.InventoryFormDTO;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

@RestController
@RequestMapping(path = "/api/inventory-forms")
public class InventoryFormResource {
    @Autowired
    InventoryFormService inventoryFormService;

//    @PreAuthorize("hasAnyAuthority('wms_inventory-audit-sheet_create','wms_inventory-audit-sheet_draft')")
    @PostMapping("/new")
    public CommonResponse createInventoryForm(@RequestBody InventoryFormDTO inventoryFormDTO) {
        return inventoryFormService.createInventoryForm(inventoryFormDTO);
    }
//    @PreAuthorize("hasAnyAuthority('wms_inventory-audit-sheet_view')")
    @PostMapping("/search")
    public CommonResponse search(@RequestBody PageFilterInput<InventoryFormDTO> input) {
        return inventoryFormService.getAll(input);
    }
//    @PreAuthorize("hasAnyAuthority('wms_inventory-audit-sheet_update','wms_inventory-audit-sheet_approve','wms_inventory-audit-sheet_send-approve')")
    @PutMapping("/update")
    public CommonResponse update(@RequestBody InventoryFormDTO inventoryFormDTO) {
        return inventoryFormService.updateInventoryForm(inventoryFormDTO);
    }
//    @PreAuthorize("hasAnyAuthority('wms_menu-inventory-audit-request_view')")
    @DeleteMapping("/{id}")
    public CommonResponse delete(@PathVariable Integer id) {
        return inventoryFormService.deleteInventoryForm(id);
    }
    @PostMapping("/import-item")
    public CommonResponse importForInventoryAudit(@RequestParam("file") MultipartFile file) throws IOException, ParseException {
        return inventoryFormService.importItemForInventoryAudit(file);
    }
    @PostMapping("/export-item")
    public CommonResponse exportInInventoryAudit(HttpServletResponse response, @RequestBody PageFilterInput<ItemDTO> input) throws IOException, ParseException{
        inventoryFormService.exportItemInInventoryForm(response, input);
        return new CommonResponse().success();
    }
    @PutMapping("/status/{status}")
    public CommonResponse changeStatus(@PathVariable("status") Integer status,@RequestBody InventoryFormDTO inventoryFormDTO) {
        return inventoryFormService.changeStatus(status, inventoryFormDTO);
    }
}
