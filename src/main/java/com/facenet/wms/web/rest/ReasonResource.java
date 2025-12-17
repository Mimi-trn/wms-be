package com.facenet.wms.web.rest;

import com.facenet.wms.service.ReasonService;
import com.facenet.wms.service.dto.ReasonDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/reason")
public class ReasonResource {

    @Autowired
    private ReasonService reasonService;

    @PostMapping("")
    public ResponseEntity<CommonResponse> addReason(@RequestBody ReasonDTO reasonDTO) throws JsonProcessingException {
        if (!StringUtils.isEmpty(reasonDTO.getImportRequestCode())) {
            return reasonService.addReasonImportRequest(reasonDTO, 1);
        }
//        else if (!StringUtils.isEmpty(reasonDTO.getGrnCode())) {
//            return reasonService.addReasonGrn(reasonDTO, 1);
//        }
        else if (!StringUtils.isEmpty(reasonDTO.getExportRequestCode())) {
            return reasonService.addReasonExportRequest(reasonDTO, 1);
        }
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse()
                .result("400","Mising code to identify", false));
    }

    @PostMapping("/revoke")
    public ResponseEntity<CommonResponse> addRevoke(@RequestBody ReasonDTO reasonDTO) throws JsonProcessingException {
        if (!StringUtils.isEmpty(reasonDTO.getImportRequestCode())) {
            return reasonService.addReasonImportRequest(reasonDTO, 2);
        }
//        else if (!StringUtils.isEmpty(reasonDTO.getGrnCode())) {
//            return reasonService.addReasonGrn(reasonDTO, 2);
//        }
        else if (!StringUtils.isEmpty(reasonDTO.getExportRequestCode())) {
            return reasonService.addReasonExportRequest(reasonDTO, 2);
        }
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse()
                .result("400","Mising code to identify", false));
    }

    @GetMapping("/import-request")
    public ResponseEntity<CommonResponse> getReasonImportRequest(
        @RequestParam(value = "code") String code,
        @RequestParam(value = "type", required = false, defaultValue = "1") Integer type
    ) {
        return reasonService.getReasonImportRequest(code, type);
    }

    @GetMapping("/export-request")
    public ResponseEntity<CommonResponse> getReasonExportRequest(
        @RequestParam(value = "code") String code,
        @RequestParam(value = "type", required = false, defaultValue = "1") Integer type
    ) {
        return reasonService.getReasonExportRequest(code, type);
    }

//    @GetMapping("/gdn")
//    public ResponseEntity<CommonResponse> getReasonGdn(
//        @RequestParam(value = "code") String code,
//        @RequestParam(value = "type", required = false, defaultValue = "1") Integer type
//    ) {
//        return reasonService.getReasonGdn(code, type);
//    }
}
