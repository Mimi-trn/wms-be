package com.facenet.wms.web.rest;

import com.facenet.wms.service.GrnService;
import com.facenet.wms.service.dto.GrnDTO;
import com.facenet.wms.service.dto.request.GrnRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(path = "api/grn")
public class GrnResource {

    @Autowired
    GrnService grnService;

    @PreAuthorize("hasAnyAuthority('wms_grn_view', 'FCIM_ADMIN')")
    @PostMapping("/all")
    public ResponseEntity<CommonResponse> getGrnList(@RequestBody PageFilterInput<GrnDTO> input) {
        return grnService.getAllGrn(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_grn_view', 'FCIM_ADMIN')")
    @GetMapping("")
    public ResponseEntity<CommonResponse> getGrnDetail(@RequestParam(value = "grnCode") String grnCode) {
        return grnService.getGrnDetailV2(grnCode);
    }

    @PostMapping(path = "/add", consumes = { "multipart/form-data" })
    public ResponseEntity<CommonResponse> createOrUpdateGrn(
        @RequestPart("textData") GrnRequest textInput,
        @RequestPart(value = "fileData", required = false) List<MultipartFile> fileInput
    ) throws IOException {
        return grnService.createGrn(textInput, fileInput);
    }

    @PreAuthorize("hasAnyAuthority('wms_grn_update', 'FCIM_ADMIN')")
    @PostMapping("/draft")
    public ResponseEntity<?> createOrUpdateDraft(@RequestBody GrnRequest grnRequest) {
        return grnService.createOrUpdateDraft(grnRequest);
    }

    @PreAuthorize("hasAnyAuthority('wms_grn_delete', 'FCIM_ADMIN')")
    @DeleteMapping("")
    public ResponseEntity<CommonResponse> deleteGrn(@RequestParam(value = "grnCode") String grnCode) {
        return grnService.deleteGrn(grnCode);
    }

    @PreAuthorize("hasAnyAuthority('wms_grn_view', 'FCIM_ADMIN')")
    @PostMapping("/pending")
    public ResponseEntity<CommonResponse> getPendingGrnList(@RequestBody PageFilterInput<GrnDTO> input) {
        return grnService.getPendingGrnList(input);
    }

    @PutMapping("/import/{grnCode}")
    public ResponseEntity<?> importGrnToWarehouse(@PathVariable(value = "grnCode") String grnCode) {
        return grnService.updateImportStatus(grnCode);
    }
}
