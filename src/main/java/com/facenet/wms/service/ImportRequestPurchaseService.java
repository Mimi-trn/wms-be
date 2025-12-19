package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.request.IqcRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ImportRequestEntityMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import io.undertow.server.handlers.form.MultiPartParserDefinition;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class ImportRequestPurchaseService {

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private FileDataService fileDataService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private ImportRequestEntityMapper importRequestEntityMapper;

    @Autowired
    private QMSService qmsService;
    @Autowired
    MailService mailService;
    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;
    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private BusinessLogService businessLogService;

    @Autowired
    private ItemRepository itemRepository;

    /**
     * Tạo/cập nhật (Nếu importRequestCode không null/empty) yêu cầu iqc
     * @param textInput
     * @param fileInput
     * @return Message thông báo đã thành công
     * @throws IOException
     */

    @Transactional
    public ResponseEntity<?> createOrUpdateImportRequest(IqcRequest textInput, List<MultipartFile> fileInput) throws IOException {
        //Valid nếu danh sách hàng hóa, Mã kho, Loại nhập không null
        if (!textInput.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Input data is invalid"));
        }

        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getPoCode())) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400","Purchase order code can not be empty", false));
        }
        PurchaseOrderEntity purchaseOrderEntity = purchaseOrderRepository.findByPoCode(textInput.getImportRequestDTO().getPoCode()).get(0);
        ImportRequestEntity importRequestEntity;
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
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setPoCode(textInput.getImportRequestDTO().getPoCode());
            importRequestEntity.setNote(textInput.getImportRequestDTO().getNote());
            importRequestEntity.setShipper(textInput.getImportRequestDTO().getShipper());
            importRequestEntity.setDeliveryAt(textInput.getImportRequestDTO().getDeliveryAt());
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
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getImportRequestCode()) || importRequestEntity.getStatus() == 0) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IQC_CREATE, importRequestEntity.getImportRequestCode());
        }
        purchaseOrderEntity.setIqcCreated(true);
        purchaseOrderEntity.setStatus(1);
        importRequestEntity.setIqcStatus(1);
        importRequestEntity.setStatus(Constants.IQC.STATUS_SENT);
        importRequestEntity.setRequestExpirationDate(textInput.getImportRequestDTO().getRequestExpirationDate());

        purchaseOrderRepository.save(purchaseOrderEntity);
        importRequestRepository.save(importRequestEntity);

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IQC.CREATE_SUCCESS));
    }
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

    //TODO DONE
    public ResponseEntity<?> createOrUpdateImportRequestDraft(IqcRequest textInput, List<MultipartFile> fileInput) throws IOException {
        ImportRequestEntity importRequestEntity;
        List<ItemEntity> itemEntityList;
        PurchaseOrderEntity purchaseOrderEntity = purchaseOrderRepository.findByPoCode(textInput.getImportRequestDTO().getPoCode()).get(0);
        //if importCode null/empty => create, else update
        boolean check = true;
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
            importRequestEntity.setPoCode(textInput.getImportRequestDTO().getPoCode());
            importRequestEntity.setNote(textInput.getImportRequestDTO().getNote());
            importRequestEntity.setRequestExpirationDate(textInput.getImportRequestDTO().getRequestExpirationDate());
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
        purchaseOrderEntity.setIqcCreated(true);
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_DRAFT);
        importRequestRepository.save(importRequestEntity);
        purchaseOrderRepository.save(purchaseOrderEntity);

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

        //TODO: xóa hàng hóa, kiện liên quan
//        itemRepository.deleteAllByImportRequestCode(code);
        businessLogService.insertDeleteLog("Tạo yêu cầu IQC",businessLogService.toDeletionLogDetail(listImportRequest.get(0)));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Delete import request successfully"));
    }

    public ResponseEntity<?> getImportRequestPurchaseDetail(String importRequestCode) {
        List<ImportRequestEntity> list = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(importRequestCode);
        if (list.size() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().success("Delete import request successfully"));
        }

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Get import request detail successfully"));
    }
}
