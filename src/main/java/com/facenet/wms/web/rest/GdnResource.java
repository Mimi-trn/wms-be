package com.facenet.wms.web.rest;

import com.facenet.wms.service.GdnService;
import com.facenet.wms.service.dto.GdnDTO;
import com.facenet.wms.service.dto.request.GdnRequestV2;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.GdnResponseV2;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(path = "/api/gdn")
public class GdnResource {

    @Autowired
    private GdnService gdnService;

    @PreAuthorize("hasAnyAuthority('wms_gdn_view', 'FCIM_ADMIN')")
    @PostMapping("/all")
    public ResponseEntity<?> getListGdn(@RequestBody PageFilterInput<GdnDTO> input) {
        return gdnService.getAllGdn(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_gdn_view', 'FCIM_ADMIN')")
    @GetMapping("/detail")
    public ResponseEntity<?> getGdnDetail(@RequestParam(value = "gdn-code") String gdnCode) {
        return gdnService.getGdnDetailV2(gdnCode);
    }

    @PreAuthorize("hasAnyAuthority('wms_gdn_create', 'wms_gdn_create', 'wms_gdn_send-approve', 'FCIM_ADMIN')")
    @PostMapping(path = "/add", consumes = { "multipart/form-data" })
    public ResponseEntity<?> createOrUpdate(
        @RequestPart("textData") GdnRequestV2 textInput,
        @RequestPart(value = "fileData", required = false) List<MultipartFile> fileInput
    ) throws IOException {
        return gdnService.createGdnV4(textInput, fileInput);
    }

    @PreAuthorize("hasAnyAuthority('wms_gdn_create', 'wms_gdn_create', 'FCIM_ADMIN')")
    @PostMapping("/add-draft")
    public ResponseEntity<?> createOrUpdateDraft(@RequestBody GdnRequestV2 input) {
        return gdnService.createGdnDraftV2(input);
    }

    @PutMapping("/update/{gdnCode}")
    public ResponseEntity<?> updateGdn(
        @PathVariable String gdnCode,
        @RequestPart(value = "fileData", required = false) List<MultipartFile> fileInput
    ) throws IOException {
        return gdnService.updateGdnV2(gdnCode, fileInput);
    }

    @PostMapping("/update-draft")
    public ResponseEntity<?> updateGdnDraft(@RequestBody GdnResponseV2 input) {
        return gdnService.updateGdnDraftV2(input);
    }

    @PutMapping("/export/{gdnCode}")
    public ResponseEntity<?> updateExportStatus(@PathVariable(value = "gdnCode") String gdnCode) throws JsonProcessingException {
        return gdnService.updateExportStatus(gdnCode);
    }
}
