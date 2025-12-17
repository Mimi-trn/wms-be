package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.request.IqcRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ImportRequestEntityMapper;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import com.facenet.wms.service.mapper.ItemMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import io.undertow.server.handlers.form.MultiPartParserDefinition;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class ImportRequestConsignmentGoodsService {

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ImportRequestEntityMapper importRequestEntityMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private ItemService itemService;

    @Autowired
    private FileDataService fileDataService;

    @Autowired
    private ConsignmentContractRepository consignmentContractRepository;
    @Autowired
    MailService mailService;
    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private QMSService qmsService;
    @Autowired
    private BusinessLogService businessLogService;

    private List<WmsBusinessDetailLogEntity> toDetailLog(ImportRequestEntity importRequestEntity){
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : importRequestEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(importRequestEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(importRequestEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }
    public ResponseEntity<?> deleteImportRequest(String code) {
        List<ImportRequestEntity> listImportRequest = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(code);
        if (listImportRequest.size() == 0) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Import request not exist"));
        }
        if (!listImportRequest.get(0).getIsActive()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Import request has deleted"));
        }
        importRequestRepository
            .findById(listImportRequest.get(0).getId())
            .ifPresent(importRequest -> {
                importRequest.setIsActive(false);
            });
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Delete import request successfully"));
    }

    @Transactional
    public ResponseEntity<?> createOrUpdateImportRequest(IqcRequest textInput, List<MultipartFile> fileInput, List<MultipartFile> reportFileList) throws IOException {
        if (!textInput.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Input data is invalid"));
        }

        if (!warehouseRepository.existsByWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode())) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("404", "Warehouse code not exist", false));
        }
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getConsignmentContractCode())) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400","contract code can not be empty", false));
        }
        ImportRequestEntity importRequestEntity;
        ImportRequestEntity importRequestOld = new ImportRequestEntity();
        List<ItemEntity> itemEntityList;
        ConsignmentContractEntity consignmentContractEntity = consignmentContractRepository.findByConsignmentContractCodeAndIsActive(textInput.getImportRequestDTO().getConsignmentContractCode(), true);
        //if importCode null/empty => create, else update
        boolean check =true;
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode())) { //create ImportRequest and Items
            check = false;
            importRequestEntity = importRequestEntityMapper.toEntity(textInput.getImportRequestDTO());
            importRequestEntity.setImportRequestCode(
                "YCNK-FCIM-" +
                    String.format(
                        "%07d",
                        (importRequestRepository.count() > 0 ? importRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                    )
            );
            if (textInput.getListItem().size() != 0) {
                itemService.createListItemByImportRequestCode(importRequestEntity, textInput.getListItem(), false);
            }
            mailService.sendMailWhenHaveNewImportRequest(
                emailConfigurationRepository.findById(3).orElse(null),
                importRequestEntity.getImportRequestCode(),
                mailService.link + "/manage-warehouse-receipt/list-of-iqc/view-request-iqc/" + importRequestEntity.getImportRequestCode());

        } else { //update ImportRequest and Items

            if (
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .size() ==
                    0
            ) {
                throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
            }

            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .get(0);
            importRequestOld = importRequestEntity;
            importRequestEntity.setImportType(textInput.getImportRequestDTO().getImportType());
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setConsignmentContractCode(textInput.getImportRequestDTO().getConsignmentContractCode());
            importRequestEntity.setNote(textInput.getImportRequestDTO().getNote());
            //update items
            itemService.updateListItemByImportRequestCode(importRequestEntity.getImportRequestCode(), textInput.getListItem(), false);
        }
        if (fileInput != null) {
            try {
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), fileInput, Constants.FILE_TYPE_OTHER);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        if (reportFileList != null) {
            try {
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), reportFileList, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode()) || importRequestEntity.getStatus().equals(Constants.IMPORT_REQUEST.STATUS_DRAFT)) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_CREATE, importRequestEntity.getImportRequestCode());
        }
        consignmentContractEntity.setIqcCreated(true);
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
//        try {
//            qmsService.callApiQmsAddIqcRequest(new IqcRequestDTO(importRequestEntity, textInput.getListItem()));
//        } catch (Exception e) {
//            throw new CustomException(HttpStatus.BAD_REQUEST, "qms.error", e.toString());
//        }
        consignmentContractRepository.save(consignmentContractEntity);
        importRequestRepository.save(importRequestEntity);
        if(check){
            businessLogService.insertUpdateLog(Constants.FUNCTION.CREATE_REQUEST_IQC,businessLogService.toUpdateLogDetail(importRequestOld,importRequestEntity));
        }else  {
            businessLogService.insertInsertionLog(Constants.FUNCTION.CREATE_REQUEST_IQC,toDetailLog(importRequestEntity));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_SUCCESS));
    }

    /**
     * Thêm mới hoặc cập nhật bản nháp
     * @param textInput
     * @param fileInput
     * @param reportFileList
     * @return
     * @throws IOException
     */
    @Transactional
    public ResponseEntity<?> createOrUpdateImportRequestDraft(IqcRequest textInput, List<MultipartFile> fileInput, List<MultipartFile> reportFileList) throws IOException {
        ImportRequestEntity importRequestEntity;
        List<ItemEntity> itemEntityList;
        ImportRequestEntity importRequestOld = new ImportRequestEntity();
        ConsignmentContractEntity consignmentContractEntity = consignmentContractRepository.findByConsignmentContractCodeAndIsActive(textInput.getImportRequestDTO().getConsignmentContractCode(), true);
        //if importCode null/empty => create, else update
        boolean check =true;
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode())) { //create ImportRequest and Items
            check = false;
            importRequestEntity = importRequestEntityMapper.toEntity(textInput.getImportRequestDTO());
            importRequestEntity.setImportRequestCode(
                "YCNK" +
                    String.format(
                        "%07d",
                        (importRequestRepository.count() > 0 ? importRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                    )
            );
            if (textInput.getListItem().size() != 0) {
                //Nếu là nhập kho khác, thêm mới list bản ghi vào csdl.
                //Nếu là các loại còn lại, tìm các hàng hóa theo id từ itemDTO, cập nhật các trường và lưu lại
                //Vì là nháp, item status luôn = null
                itemService.createListItemByImportRequestCode(importRequestEntity, textInput.getListItem(), true);
            }
        } else { //update ImportRequest and Items
            if (
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .size() ==
                    0
            ) {
                throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
            }
            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .get(0);
            importRequestOld = importRequestEntity;
            importRequestEntity.setImportType(textInput.getImportRequestDTO().getImportType());
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setConsignmentContractCode(textInput.getImportRequestDTO().getConsignmentContractCode());
            importRequestEntity.setNote(textInput.getImportRequestDTO().getNote());
            //update items
            itemService.updateListItemByImportRequestCode(importRequestEntity.getImportRequestCode(), textInput.getListItem(), true);
        }

        if (fileInput != null) {
            try {
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), fileInput, Constants.FILE_TYPE_OTHER);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        if (reportFileList != null) {
            try {
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), reportFileList, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        consignmentContractEntity.setIqcCreated(true);
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_DRAFT);
        consignmentContractRepository.save(consignmentContractEntity);
        importRequestRepository.save(importRequestEntity);
        if(check){
            businessLogService.insertUpdateLog(Constants.FUNCTION.CREATE_REQUEST_IQC,businessLogService.toUpdateLogDetail(importRequestOld,importRequestEntity));
        }else  {
            businessLogService.insertInsertionLog(Constants.FUNCTION.CREATE_REQUEST_IQC,toDetailLog(importRequestEntity));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_DRAFT_SUCCESS));
    }
}
