package com.facenet.wms.web.rest;

import com.facenet.wms.service.*;
import com.facenet.wms.service.dto.ExportRequestDTO;
import com.facenet.wms.service.dto.request.ExportRequestV2;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping(path = "/api/export-request")
public class ExportRequestResource {

    @Autowired
    private ExportRequestService exportRequestService;

    @PreAuthorize("hasAnyAuthority('wms_export-request_view', 'FCIM_ADMIN')")
    @PostMapping("")
    public ResponseEntity<?> getListExportRequest(@RequestBody PageFilterInput<ExportRequestDTO> input) {
        try {
            return exportRequestService.getAllExportRequest(input);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyAuthority('wms_export-request_view', 'FCIM_ADMIN')")
    @GetMapping("/detail")
    public ResponseEntity<?> getExportRequestDetail(
        @RequestParam (value = "export-request-code") String exportRequestCode) {
        try {
            return exportRequestService.getExportRequestDetail(exportRequestCode);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyAuthority('wms_export-request_create', 'wms_export-request_create', 'FCIM_ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<?> createOrUpdate(@RequestBody ExportRequestV2 input) throws JsonProcessingException {
            return exportRequestService.createOrUpdateExportRequest(input);
    }
//    public ResponseEntity<?> createOrUpdate(@RequestBody ExportRequestV2 input) {
//        return exportRequestService.createOrUpdateExportRequestV2(input);
//    }

    @PreAuthorize("hasAnyAuthority('wms_export-request_create', 'wms_export-request_create', 'FCIM_ADMIN')")
    @PostMapping("/add-draft")
    public ResponseEntity<?> createOrUpdateDraft(@RequestBody ExportRequestV2 input) {
        try {
            return exportRequestService.createOrUpdateExportRequestDraft(input);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyAuthority('wms_export-request_create', 'wms_export-request_create', 'FCIM_ADMIN')")
    @PostMapping("/add-aps")
    public ResponseEntity<?> createAps(@RequestBody ExportRequestV2 input) {
        return exportRequestService.createExportRequestAps(input);
    }

    @GetMapping("/detail-aps")
    public ResponseEntity<?> getExportRequestDetailByWoCode(
        @RequestParam (value = "wo-code") String woCode) {
        return exportRequestService.getExportRequestByWoCode(woCode);
    }
}
