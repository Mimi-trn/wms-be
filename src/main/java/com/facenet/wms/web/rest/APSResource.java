package com.facenet.wms.web.rest;

import com.facenet.wms.service.*;
import com.facenet.wms.service.dto.request.GdnAPSRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api")
public class APSResource {

    @Autowired
    private APSService apsService;
    @Autowired
    private PackageService packageService;

    @PostMapping("/gdn/add-aps")
    public ResponseEntity<?> createGdnAps(@RequestBody GdnAPSRequest input) {
        return apsService.createGdnAps(input);
    }

    @GetMapping("/aps/production/total-import")
    public ResponseEntity<?> returnWoProductListImport() {
        return packageService.getWoProductListImport();
    }

    @PostMapping("/update-status-importing")
    public CommonResponse updateWoImporting(@RequestParam String woCode, @RequestParam String productCode) {
        return apsService.updateWoImporting(woCode, productCode);
    }

    @PostMapping("/update-status-finish")
    public CommonResponse updateWoFinish(@RequestParam String woCode, @RequestParam String productCode) {
        return apsService.finishWorkOrder(woCode, productCode);
    }
}
