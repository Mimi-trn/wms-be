package com.facenet.wms.web.rest;

import com.facenet.wms.service.OwtrService;
import com.facenet.wms.service.dto.OwtrDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/owtr")
public class OwtrResource {

    @Autowired
    private OwtrService owtrService;

    @PreAuthorize("hasAnyAuthority('wms_owtr_view', 'FCIM_ADMIN')")
    @PostMapping("/all")
    public ResponseEntity<CommonResponse> getListOwtr(@RequestBody PageFilterInput<OwtrDTO> input) {
        return owtrService.getAll(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_owtr_view', 'FCIM_ADMIN')")
    @GetMapping("")
    public ResponseEntity<CommonResponse> getDetailOwtr(@RequestParam(value = "transfer-code") String transferCode) {
        return owtrService.getDetail(transferCode);
    }
}
