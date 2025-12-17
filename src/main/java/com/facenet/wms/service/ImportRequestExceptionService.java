package com.facenet.wms.service;

import com.facenet.wms.domain.ImportRequestEntity;
import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.QmsMksImportRequestDTO;
import com.facenet.wms.service.dto.QmsMksItemsDTO;
import com.facenet.wms.service.dto.request.IqcRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ImportRequestEntityMapper;
import com.facenet.wms.service.mapper.ItemMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.undertow.server.handlers.form.MultiPartParserDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;

@Slf4j
@Service
@Transactional
public class ImportRequestExceptionService {

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private FileDataRepository fileDataRepository;

    @Autowired
    private ImportRequestEntityMapper importRequestEntityMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private FileDataService fileDataService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private QMSService qmsService;
    @Autowired
    MailService mailService;
    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;

    @Autowired
    private WebSocketService webSocketService;

    public ResponseEntity<?> createOrUpdateImportRequest(IqcRequest textInput, List<MultipartFile> fileInput, List<MultipartFile> reportFileList) throws IOException {
        if (!textInput.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Input data is invalid"));
        }

        ImportRequestEntity importRequestEntity;
        for (ItemDTO itemDTO : textInput.getListItem()) {
            if (!itemDTO.isValid()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().message("Item data is invalid"));
            }
        }
        //if importCode null/empty => create, else update
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode())) { //create ImportRequest and Items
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
            importRequestEntity.setImportType(textInput.getImportRequestDTO().getImportType());
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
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
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_SUCCESS));
    }

    public ImportRequestEntity createOrUpdateImportRequestForGdn(IqcRequest textInput, String requestCode) throws IOException {
        if (!warehouseRepository.existsByWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode())) {
            throw new NotFoundException( "Warehouse code not exist");
        }
        ImportRequestEntity importRequestEntity;

        for (ItemDTO itemDTO : textInput.getListItem()) {
            if (!itemDTO.isValid()) {
                throw new BadRequestException( "Item data is invalid");
            }
        }
        //if importCode null/empty => create, else update
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode())) { //create ImportRequest and Items
            importRequestEntity = importRequestEntityMapper.toEntity(textInput.getImportRequestDTO());
            importRequestEntity.setImportRequestCode(requestCode);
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
            importRequestEntity.setImportType(textInput.getImportRequestDTO().getImportType());
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setNote(textInput.getImportRequestDTO().getNote());
            //update items
            itemService.updateListItemByImportRequestCode(importRequestEntity.getImportRequestCode(), textInput.getListItem(), false);
        }

        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode()) || importRequestEntity.getStatus().equals(Constants.IMPORT_REQUEST.STATUS_DRAFT)) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_CREATE, importRequestEntity.getImportRequestCode());
        }

        importRequestEntity.setIqcStatus(1);
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_COMPLETE);

        return importRequestRepository.save(importRequestEntity);
    }

    public ResponseEntity<?> createOrUpdateImportRequestDraft(IqcRequest textInput, List<MultipartFile> fileInput, List<MultipartFile> reportFileList) throws IOException {
        ImportRequestEntity importRequestEntity;
        //if importCode null/empty => create, else update
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode())) { //create ImportRequest and Items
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
                throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
            }
            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .get(0);
            importRequestEntity.setImportType(textInput.getImportRequestDTO().getImportType());
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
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
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_DRAFT);
        importRequestRepository.save(importRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_DRAFT_SUCCESS));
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

    public ResponseEntity<?> createOrUpdateImportRequestNgAfterFinalQc(QmsMksImportRequestDTO importRequestDTO) throws IOException {

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(importRequestDTO);
            log.info("!!! Dữ liệu chi tiết từ QMS:\n{}", json);
        } catch (JsonProcessingException e) {
            log.error("Lỗi khi chuyển importRequestDTO sang JSON: ", e);
        }

        ImportRequestEntity importRequestEntity;
        //Nếu importRequestCode null/empty => Tự gen theo format
        importRequestEntity = importRequestEntityMapper.toEntity(importRequestDTO);
        importRequestEntity.setImportRequestCode(
            "YCNK-QMS-FCIM-" +
                String.format(
                    "%07d",
                    (importRequestRepository.count() > 0 ? importRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                )
        );
        //Set các trường default
        importRequestEntity.setImportType(Constants.IMPORT_TYPE_FAULT);
        String newNote = "Hàng lỗi từ: " + importRequestDTO.getNote();
        importRequestEntity.setNote(newNote);
        itemService.createListItemByCodeQms(importRequestEntity, importRequestDTO.getItemsDTOList(), false);
        //Nếu là tạo mới, gửi thông báo
        if (StringUtils.isEmpty(importRequestDTO.getImportRequestCode()) || importRequestEntity.getStatus().equals(Constants.IMPORT_REQUEST.STATUS_DRAFT)) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_CREATE, importRequestEntity.getImportRequestCode());
        }
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
        importRequestRepository.save(importRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_SUCCESS));
    }

    public ResponseEntity<?> createOrUpdateImportRequestNgAfterFinishJob(QmsMksImportRequestDTO importRequestDTO) throws IOException {

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(importRequestDTO);
            log.info("!!! Dữ liệu chi tiết từ QMS:\n{}", json);
        } catch (JsonProcessingException e) {
            log.error("Lỗi khi chuyển importRequestDTO sang JSON: ", e);
        }

        ImportRequestEntity importRequestEntity;
        //Nếu importRequestCode null/empty => Tự gen theo format
        importRequestEntity = importRequestEntityMapper.toEntity(importRequestDTO);
        String newImportRequestCode = "YCNKQMS-FCIM-" + String.format("%07d", (importRequestRepository.count() > 0 ? importRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1);
        importRequestEntity.setImportRequestCode(newImportRequestCode);
        importRequestEntity.setImportType(Constants.IMPORT_TYPE_FAULT);

        List<ItemEntity> items = new ArrayList<>();
        for (QmsMksItemsDTO itemsDTO : importRequestDTO.getItemsDTOList()) {
            ItemEntity item = new ItemEntity();
            item.setImportRequestCode(newImportRequestCode);
            item.setProductCode(itemsDTO.getProductCode());
            item.setItemName(itemsDTO.getItemName());
            item.setRequestQuantity(itemsDTO.getRequestQuantityNg());
            item.setOpenQuantity(itemsDTO.getRequestQuantity());
            item.setInventoryQuantity(0.0);
            item.setWarehouseCode(itemsDTO.getWarehouse());
            items.add(item);
        }
        itemRepository.saveAll(items);

        //Nếu là tạo mới, gửi thông báo
        if (StringUtils.isEmpty(importRequestDTO.getImportRequestCode()) || importRequestEntity.getStatus().equals(Constants.IMPORT_REQUEST.STATUS_DRAFT)) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_CREATE, importRequestEntity.getImportRequestCode());
        }
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
        importRequestRepository.save(importRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_SUCCESS));
    }

}
