package com.facenet.wms.web.rest;

import com.facenet.wms.service.VendorParamService;
import com.facenet.wms.service.dto.VendorParamDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/vendor-param")
public class VendorParamResource {
    @Autowired
    private VendorParamService vendorParamService;

    @PostMapping("")
    public ResponseEntity<?> getVendorParamInfo(@RequestBody VendorParamDTO vendorParamDTO) {
        return vendorParamService.getVendorParamInfo(vendorParamDTO);
    }
}
