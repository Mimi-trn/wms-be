package com.facenet.wms.web.rest;

import com.facenet.wms.service.InventoryFormItemService;
import com.facenet.wms.service.dto.InventoryFormItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory-form-item")
public class InventoryFormItemResource {

    @Autowired
    private InventoryFormItemService itemService;

    @PostMapping("/search")
    public CommonResponse getItemForInventory(@RequestBody PageFilterInput<InventoryFormItemDTO> input) {
        return itemService.getItemForInventory(input);
    }
}
