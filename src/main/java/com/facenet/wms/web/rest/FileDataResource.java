package com.facenet.wms.web.rest;

import com.facenet.wms.service.FileDataService;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.utils.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


@RestController
@RequestMapping(path = "/api/file")
public class FileDataResource {
    @Autowired
    private FileDataService fileDataService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("import_request_code") String importRequestCode, @RequestPart("fileData") MultipartFile fileInput) {
        return fileDataService.uploadFile(importRequestCode, fileInput);
    }

    @PostMapping("/download/{file_id}")
    public ResponseEntity<?> downloadFile(@PathVariable("file_id") Integer fileId) {
        return fileDataService.downloadFile(fileId);
    }

    @PostMapping("/delete/{file_id}")
    public ResponseEntity<?> deleteFile(@PathVariable("file_id") Integer fileId) {
        return fileDataService.deleteFile(fileId);
    }

    @PostMapping("/uploadMultiple/{import_request_code}")
    public ResponseEntity<?> uploadMultipleFiles(@PathVariable("import_request_code") String importRequestCode, @RequestPart("fileData") List<MultipartFile> fileInput) throws IOException {
        fileDataService.uploadMultipleFile(importRequestCode, fileInput, Constants.FILE_TYPE_OTHER);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Upload successfully"));
    }

    @GetMapping("")
    public ResponseEntity<?> getListFileByImportRequest(
        @RequestParam("import_request_code") String code,
        @RequestParam(value = "type", required = false, defaultValue = "1") Integer type) {
        return fileDataService.getListFileByImportRequest(code, type);
    }

    @GetMapping("/{grnCode}/{type}")
    public ResponseEntity<?> getListFileByGrnCode(
        @PathVariable("grnCode") String code,
        @PathVariable("type") Integer type) {
        return fileDataService.getListFileByNoteCode(code, type);
    }
}
