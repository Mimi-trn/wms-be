package com.facenet.wms.service;

import com.facenet.wms.domain.ImportRequestEntity;
import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.request.IqcRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.mapper.ImportRequestEntityMapper;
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

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ImportRequestReturnedGoodsService {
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
    private QMSService qmsService;
    @Autowired
    private MDMService mdmService;
    @Autowired
    MailService mailService;
    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;
    @Autowired
    ProductOrderRepository productOrderRepository;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private BusinessLogService businessLogService;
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

        businessLogService.insertDeleteLog(Constants.FUNCTION.CREATE_REQUEST_IQC,businessLogService.toDeletionLogDetail(listImportRequest.get(0)));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Delete import request successfully"));
    }

    public ResponseEntity<?> createOrUpdateImportRequest(IqcRequest textInput, List<MultipartFile> fileInput, List<MultipartFile> reportFileList) throws IOException {
        if (!textInput.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Input data is invalid"));
        }

        if (!warehouseRepository.existsByWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode())) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("404", "Warehouse code not exist", false));
        }
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getSoCode())) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400","sell order code can not be empty", false));
        }
        ImportRequestEntity importRequestEntity;
        List<ItemEntity> itemEntityList;
        //if importCode null/empty => create, else update
        boolean check = true;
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
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Import request not exist", false));
            }
            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .get(0);
            importRequestEntity.setImportType(textInput.getImportRequestDTO().getImportType());
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setCustomerCode(textInput.getImportRequestDTO().getCustomerCode());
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
        importRequestEntity.setIqcStatus(1);
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
//        try {
//            qmsService.callApiQmsAddIqcRequest(new IqcRequestDTO(importRequestEntity, textInput.getListItem()));
//        } catch (Exception e) {
//            throw new CustomException(HttpStatus.BAD_REQUEST, "qms.error", e.toString());
//        }
        importRequestRepository.save(importRequestEntity);
        if(check){
            businessLogService.insertUpdateLog("Tạo yêu cầu IQC",businessLogService.toUpdateLogDetail(importRequestEntity,importRequestEntityMapper.toEntity(textInput.getImportRequestDTO())));
        }else {
            businessLogService.insertInsertionLog("Tạo yêu cầu IQC",toDetailLog(importRequestEntityMapper.toEntity(textInput.getImportRequestDTO())));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_SUCCESS));
    }

    public ResponseEntity<?> createOrUpdateImportRequestDraft(IqcRequest textInput, List<MultipartFile> fileInput, List<MultipartFile> reportFileList) throws IOException {
        ImportRequestEntity importRequestEntity;
        List<ItemEntity> itemEntityList;
        //if importCode null/empty => create, else update
        boolean check = true;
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
                itemService.createListItemByImportRequestCode(importRequestEntity, textInput.getListItem(), true);
            }
        } else { //update ImportRequest and Items
            if (
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .size() ==
                    0
            ) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Import request not exist", false));
            }
            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .get(0);
            importRequestEntity.setImportType(textInput.getImportRequestDTO().getImportType());
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setCustomerCode(textInput.getImportRequestDTO().getCustomerCode());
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
        importRequestEntity.setStatus(0);
        importRequestRepository.save(importRequestEntity);
        if(check){
            businessLogService.insertUpdateLog("Tạo yêu cầu IQC",businessLogService.toUpdateLogDetail(importRequestEntity,importRequestEntityMapper.toEntity(textInput.getImportRequestDTO())));
        }else {
            businessLogService.insertInsertionLog("Tạo yêu cầu IQC",toDetailLog(importRequestEntityMapper.toEntity(textInput.getImportRequestDTO())));
        }

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_DRAFT_SUCCESS));
    }
    private List<WmsBusinessDetailLogEntity> toDetailLog(ImportRequestEntity emailConfigurationEntity){
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : emailConfigurationEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(emailConfigurationEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(emailConfigurationEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

}
