package com.facenet.wms.web.rest;

import com.facenet.wms.service.FileDataService;
import com.facenet.wms.service.ImportRequestExceptionService;
import com.facenet.wms.service.ImportRequestProductionService;
import com.facenet.wms.service.QMSService;
import com.facenet.wms.service.dto.QmsMksImportRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping(path = "/api/qms")
public class QMSResource {

    @Autowired
    private FileDataService fileDataService;
    @Autowired
    private QMSService qmsService;
    @Autowired
    private ImportRequestProductionService importRequestProductionService;
    @Autowired
    private ImportRequestExceptionService importRequestExceptionService;

    @GetMapping("/{code}")
    public ResponseEntity<?> getListFileByCode(@PathVariable("code") String code) {
        return fileDataService.getListFileByIqcRequestQMS(code);
    }

    @GetMapping("/download/{file_id}")
    public ResponseEntity<?> downloadFileQms(@PathVariable("file_id") Integer fileId) {
        return fileDataService.downloadFileQms(fileId);
    }

    @GetMapping("/gdn/{woCode}")
    public ResponseEntity<?> getWoItemListQms(@PathVariable("woCode") String gdnCode) {
        return qmsService.getWoMaterialListExportV2(gdnCode);
    }

    @PostMapping("/import-request/production/new")
    public ResponseEntity<?> createImportRequestProduct(@RequestBody QmsMksImportRequestDTO qmsMksImportRequestDTO) throws IOException {
        return importRequestProductionService.createOrUpdateImportRequestAfterFinalQc(qmsMksImportRequestDTO);
    }

    @PostMapping("/import-request/ng/new")
    public ResponseEntity<?> createImportRequestNg(@RequestBody QmsMksImportRequestDTO qmsMksImportRequestDTO) throws IOException {
        return importRequestExceptionService.createOrUpdateImportRequestNgAfterFinalQc(qmsMksImportRequestDTO);
    }

    @GetMapping("/production/total-import/{woCode}")
    public ResponseEntity<?> returnWoProductListImport(@PathVariable("woCode") String woCode) {
        return qmsService.getWoProductListImportByWoCode(woCode);
    }

    @GetMapping("/production/testNoti/{importRequestCode}")
    public ResponseEntity<?> testNoti(@PathVariable("importRequestCode") String importRequestCode) {
        return qmsService.notiWarehouseImportfinalQCDone(importRequestCode);
    }

    @PostMapping("/import-request/ng/new/v2")
    public ResponseEntity<?> createImportRequestNgV2(@RequestBody QmsMksImportRequestDTO qmsMksImportRequestDTO) throws IOException {
        return importRequestExceptionService.createOrUpdateImportRequestNgAfterFinishJob(qmsMksImportRequestDTO);
    }
}
