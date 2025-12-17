package com.facenet.wms.web.rest;

import com.facenet.wms.service.MDMService;
import com.facenet.wms.service.dto.CoittDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.PageResponse;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mdm")
public class MdmResource {

    @Autowired
    private MDMService mdmService;

    @PostMapping("/items")
    public ResponseEntity<PageResponse<List<CoittDTO>>> getAllItem(@RequestBody PageFilterInput<CoittDTO> input) {
        return mdmService.callApiMdmProduct(input);
    }
}
