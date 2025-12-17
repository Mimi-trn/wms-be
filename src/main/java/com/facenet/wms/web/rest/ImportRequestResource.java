package com.facenet.wms.web.rest;

import com.facenet.wms.service.*;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.WmsImportRequestDTO;
import com.facenet.wms.service.dto.request.IqcRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(path = "/api/import-request")
public class ImportRequestResource {

    @Autowired
    private ImportRequestService importRequestService;

    @Autowired
    private ImportRequestExceptionService importRequestExceptionService;

    @Autowired
    private ImportRequestPurchaseService importRequestPurchaseService;

    @Autowired
    private ImportRequestReturnedGoodsService importRequestReturnedGoodsService;

    @Autowired
    private ImportRequestConsignmentGoodsService importRequestConsignmentGoodsService;

    @Autowired
    private ImportRequestProductionService importRequestProductionService;

    @Autowired
    private QMSService qmsService;
    @Autowired
    private ImportRequestSurplusMaterialsService importRequestSurplusMaterialsService;

    @PostMapping("")
    public ResponseEntity<?> getListImportRequest(
        @RequestBody PageFilterInput<WmsImportRequestDTO> input,
        @RequestParam(value = "process", required = false, defaultValue = "false") Boolean isProcess,
        @RequestParam(value = "type", required = false, defaultValue = "0") Integer type
    ) {
        try {
            return importRequestService.getListImportRequest(input, isProcess, type);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyAuthority('wms_iqc_create','wms_import-request_create','wms_import-request_update','wms_iqc_update', 'FCIM_ADMIN')")
    @PostMapping(path = "/create-update", consumes = { "multipart/form-data" })
    public ResponseEntity<?> createOrUpdateImportRequest(
        @RequestParam("import_request_type") Integer importRequestType,
        @RequestPart("textData") IqcRequest textInput,
        @RequestPart(value = "fileData", required = false) List<MultipartFile> fileInput,
        @RequestPart(value = "reportData", required = false) List<MultipartFile> reportFileList
    ) {
        try {
            return switch (importRequestType) {
                case 1 -> importRequestPurchaseService.createOrUpdateImportRequest(textInput, fileInput);
                case 2 -> importRequestProductionService.createOrUpdateImportRequest(textInput, reportFileList);
                case 3 -> importRequestSurplusMaterialsService.createOrUpdateImportRequest(textInput, fileInput, reportFileList);
                case 4 -> importRequestConsignmentGoodsService.createOrUpdateImportRequest(textInput, fileInput, reportFileList);
                case 5 -> importRequestReturnedGoodsService.createOrUpdateImportRequest(textInput, fileInput, reportFileList);
                case 6 -> importRequestExceptionService.createOrUpdateImportRequest(textInput, fileInput, reportFileList);
                default -> ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new CommonResponse<>().isOk(false).message("Incorrect import request type"));
            };
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    @PreAuthorize("hasAnyAuthority('wms_iqc_create','wms_import-request_create','wms_import-request_update','wms_iqc_update', 'FCIM_ADMIN')")
    @PostMapping(path = "/create-update-draft", consumes = { "multipart/form-data" })
    public ResponseEntity<?> createOrUpdateImportRequestDraft(
        @RequestParam("import_request_type") Integer importRequestType,
        @RequestPart("textData") IqcRequest textInput,
        @RequestPart(value = "fileData", required = false) List<MultipartFile> fileInput,
        @RequestPart(value = "reportData", required = false) List<MultipartFile> reportFileInput
    ) {
        try {
            return switch (importRequestType) {
                case 1 -> importRequestPurchaseService.createOrUpdateImportRequestDraft(textInput, fileInput);
                case 2 -> importRequestProductionService.createOrUpdateImportRequestDraft(textInput, reportFileInput);
                case 3 -> importRequestSurplusMaterialsService.createOrUpdateImportRequestDraft(textInput, fileInput, reportFileInput);
                case 4 -> importRequestConsignmentGoodsService.createOrUpdateImportRequestDraft(textInput, fileInput, reportFileInput);
                case 5 -> importRequestReturnedGoodsService.createOrUpdateImportRequestDraft(textInput, fileInput, reportFileInput);
                case 6 -> importRequestExceptionService.createOrUpdateImportRequestDraft(textInput, fileInput, reportFileInput);
                default -> ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new CommonResponse<>().isOk(false).message("Incorrect import request type"));
            };
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    @PostMapping("/{code}")
    public ResponseEntity<?> deleteImportRequest(
        @RequestParam(name = "import_request_type") Integer importRequestType,
        @PathVariable(name = "code") String code,
        @RequestBody WmsImportRequestDTO importRequestDTO
    ) {
        try {
            return switch (importRequestType) {
                case 1 -> importRequestPurchaseService.deleteImportRequest(code);
                case 3 -> importRequestSurplusMaterialsService.deleteImportRequest(code);
                case 4 -> importRequestConsignmentGoodsService.deleteImportRequest(code);
                case 5 -> importRequestReturnedGoodsService.deleteImportRequest(code);
                case 6 -> importRequestExceptionService.deleteImportRequest(code);
                default -> ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new CommonResponse<>().isOk(false).message("Incorrect import request type"));
            };
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    @GetMapping("/detail")
    public ResponseEntity<?> getImportRequestDetail(
        @RequestParam("code") String code,
        @RequestParam(value = "qc-passed", required = false, defaultValue = "false") Boolean qcPassed) {
        return importRequestService.getImportRequestDetail(code, qcPassed);
    }

    @PreAuthorize("hasAnyAuthority('wms_iqc_update','wms_import-request_update', 'FCIM_ADMIN')")
    @GetMapping("/change-status")
    public ResponseEntity<?> changeStatus(@RequestParam("code") String code, @RequestParam("status") Integer status) {
        return importRequestService.changeStatus(code, status);
    }

    @PutMapping("/iqc")
    public ResponseEntity<?> changeToIqc(@RequestParam(value = "import-request-code") String code,
                                         @RequestBody List<ItemDTO> itemDTOList) {
        return importRequestService.changeToIqc(code, itemDTOList);
    }

    @PutMapping("/resend/{id}")
    public ResponseEntity<?> resendAfterRefuse(@PathVariable Integer id,
                                               @RequestPart("textData") List<ItemDTO> textData,
                                               @RequestPart(value = "fileData", required = false) List<MultipartFile> fileData,
                                               @RequestPart(value = "reportData", required = false) List<MultipartFile> reportData) throws IOException {
        return importRequestService.updateRequestAfterRefuse(id, textData, fileData, reportData);
    }

    @PutMapping("/resendV2/{id}")
    public ResponseEntity<?> resendAfterRefuse(@PathVariable Integer id,
                                               @RequestPart("textData") List<ItemDTO> textData,
                                               @RequestPart("importRequest") WmsImportRequestDTO importRequestDTO,
                                               @RequestPart(value = "fileData", required = false) List<MultipartFile> fileData,
                                               @RequestPart(value = "reportData", required = false) List<MultipartFile> reportData) throws IOException {
        return importRequestService.updateRequestAfterRefuseV2(id,importRequestDTO, textData, fileData, reportData);
    }

    @PostMapping("/total-request-quantity")
    public CommonResponse<Double> getTotalRequestQuantity(@RequestBody List<String> sellOrderProducts) {
        Double totalRequestQuantity = importRequestService.getTotalRequestQuantityBySellOrderProducts(sellOrderProducts);
        return new CommonResponse<>().success().data(totalRequestQuantity);
    }

    @PostMapping("/approve")
    public ResponseEntity<?> update(@RequestParam("import_request_code") String importRequestCode, @RequestBody List<ItemDTO> listItem) {
        return importRequestService.approve(importRequestCode, listItem);
    }
}
