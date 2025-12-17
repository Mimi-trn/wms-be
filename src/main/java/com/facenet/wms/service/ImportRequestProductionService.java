package com.facenet.wms.service;

import com.facenet.wms.domain.ImportRequestEntity;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.EmailConfigurationRepository;
import com.facenet.wms.repository.ImportRequestRepository;
import com.facenet.wms.repository.PurchaseOrderRepository;
import com.facenet.wms.repository.WarehouseRepository;
import com.facenet.wms.service.dto.QmsMksImportRequestDTO;
import com.facenet.wms.service.dto.request.IqcRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ImportRequestEntityMapper;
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

import java.io.IOException;
import java.util.List;


@Slf4j
@Service
@Transactional
public class ImportRequestProductionService {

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
    MailService mailService;
    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private ImportRequestEntityMapper importRequestEntityMapper;
    @Autowired
    private APSService apsService;


    public ResponseEntity<?> createOrUpdateImportRequest(IqcRequest textInput, List<MultipartFile> reportFileList) throws IOException {
        //Valid nếu danh sách hàng hóa, Mã kho, Loại nhập không null
        if (!textInput.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Input data is invalid"));
        }

        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getWoCode())) {
            throw new CustomException(HttpStatus.NOT_FOUND, "wo.empty");
        }
        ImportRequestEntity importRequestEntity;
        //Nếu importRequestCode null/empty => Tự gen theo format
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
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Import request not exist", false));
            }
            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .get(0);
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setNote(textInput.getImportRequestDTO().getNote());
            importRequestEntity.setShipper(textInput.getImportRequestDTO().getShipper());
            importRequestEntity.setDeliveryAt(textInput.getImportRequestDTO().getDeliveryAt());
            //update items
            itemService.updateListItemByImportRequestCode(importRequestEntity.getImportRequestCode(), textInput.getListItem(), false);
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

        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
        importRequestRepository.save(importRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_SUCCESS));
    }

    public ResponseEntity<?> createOrUpdateImportRequestDraft(IqcRequest textInput, List<MultipartFile> reportFileList) throws IOException {
        //Valid nếu danh sách hàng hóa, Mã kho, Loại nhập không null
        if (!warehouseRepository.existsByWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode())) {
            throw new CustomException(HttpStatus.NOT_FOUND, "warehouse.notfound", textInput.getImportRequestDTO().getWarehouseCode());
        }
        if (StringUtils.isEmpty(textInput.getImportRequestDTO().getWoCode())) {
            throw new CustomException(HttpStatus.NOT_FOUND, "wo.empty");
        }
        ImportRequestEntity importRequestEntity;
        //Nếu importRequestCode null/empty => Tự gen theo format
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
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Import request not exist", false));
            }
            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(textInput.getImportRequestDTO().getImportRequestCode())
                    .get(0);
            importRequestEntity.setWarehouseCode(textInput.getImportRequestDTO().getWarehouseCode());
            importRequestEntity.setNote(textInput.getImportRequestDTO().getNote());
            importRequestEntity.setShipper(textInput.getImportRequestDTO().getShipper());
            importRequestEntity.setDeliveryAt(textInput.getImportRequestDTO().getDeliveryAt());
            //update items
            itemService.updateListItemByImportRequestCode(importRequestEntity.getImportRequestCode(), textInput.getListItem(), true);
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

    /**
     * Tạo yêu cầu sau giai đoạn final qc
     * @param importRequestDTO
     * @return
     * @throws IOException
     */
    public ResponseEntity<?> createOrUpdateImportRequestAfterFinalQc(QmsMksImportRequestDTO importRequestDTO) throws IOException {
        //Valid nếu danh sách hàng hóa, Mã kho, Loại nhập không null
//        if (StringUtils.isEmpty(importRequestDTO.getWoCode())) {
//            throw new CustomException(HttpStatus.NOT_FOUND, "wo.empty");
//        }
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(importRequestDTO);
            log.info("!!! Dữ liệu chi tiết từ QMS:\n{}", json);
        } catch (JsonProcessingException e) {
            log.error("Lỗi khi chuyển importRequestDTO sang JSON: ", e);
        }

        ImportRequestEntity importRequestEntity;
        //Nếu importRequestCode null/empty => Tự gen theo format
        if (StringUtils.isEmpty(importRequestDTO.getImportRequestCode())) { //create ImportRequest and Items
            importRequestEntity = importRequestEntityMapper.toEntity(importRequestDTO);
            importRequestEntity.setImportRequestCode(
                "YCNKQMS-FCIM-" +
                    String.format(
                        "%07d",
                        (importRequestRepository.count() > 0 ? importRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                    )
            );
            //Set các trường default
//            importRequestEntity.setWarehouseCode(Constants.PRODUCTION_WAREHOUSE);
            importRequestEntity.setImportType(Constants.IMPORT_TYPE_PRODUCT);
            itemService.createListItemByCodeQms(importRequestEntity, importRequestDTO.getItemsDTOList(), false);
            mailService.sendMailWhenHaveNewImportRequest(
                emailConfigurationRepository.findById(3).orElse(null),
                importRequestEntity.getImportRequestCode(),
                mailService.link + "/manage-warehouse-receipt/list-of-iqc/view-request-iqc/" + importRequestEntity.getImportRequestCode());
        } else { //update ImportRequest and Items
            if (
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(importRequestDTO.getImportRequestCode())
                    .size() ==
                    0
            ) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Import request not exist", false));
            }
            //update importRequest
            importRequestEntity =
                importRequestRepository
                    .findByImportRequestCodeAndIsActiveTrue(importRequestDTO.getImportRequestCode())
                    .get(0);
            importRequestEntity.setWarehouseCode(importRequestDTO.getWarehouseCode());
            importRequestEntity.setNote(importRequestDTO.getNote());
            //update items
//            itemService.updateListItemByImportRequestCode(importRequestEntity.getImportRequestCode(), importRequestDTO.getItemsDTOList(), false);
        }
//        //TODO cập nhật trạng thái wo
        //apsService.updateWoImporting(importRequestDTO.getWoCode(), importRequestDTO.getProductCode());
        //Nếu là tạo mới, gửi thông báo
        if (StringUtils.isEmpty(importRequestDTO.getImportRequestCode()) || importRequestEntity.getStatus().equals(Constants.IMPORT_REQUEST.STATUS_DRAFT)) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_CREATE, importRequestEntity.getImportRequestCode());
        }
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
        importRequestRepository.save(importRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.CREATE_SUCCESS));
    }
}
