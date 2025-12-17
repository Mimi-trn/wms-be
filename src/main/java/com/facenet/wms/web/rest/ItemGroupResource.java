package com.facenet.wms.web.rest;

import com.facenet.wms.service.ItemGroupService;
import com.facenet.wms.service.dto.ItemGroupDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/item-group")
@RestController
public class ItemGroupResource {

    @Autowired
    private ItemGroupService itemGroupService;

    @PostMapping("/list")
    public ResponseEntity<CommonResponse> getItemGroupList(@RequestBody PageFilterInput<ItemGroupDTO> input) {
        return itemGroupService.getItemGroupList(input);
    }

    @PostMapping("/item-list")
    public ResponseEntity<CommonResponse> getItemList(@RequestBody PageFilterInput<ItemGroupDTO> input) {
        return itemGroupService.getItemList(input);
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody ItemGroupDTO input) {
        return itemGroupService.create(input);
    }

    @PostMapping("/warning")
    public ResponseEntity<?> warning(@RequestBody ItemGroupDTO input) {
        return itemGroupService.warning();
    }
}
