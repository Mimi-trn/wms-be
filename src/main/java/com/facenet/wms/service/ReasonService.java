package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.ReasonDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ReasonMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReasonService {

    private static final Logger logger = LoggerFactory.getLogger(ReasonService.class);

    @Autowired
    private ReasonRepository reasonRepository;

    @Autowired
    private GrnRepository grnRepository;

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private ExportRequestRepository exportRequestRepository;

    @Autowired
    private GdnRepository gdnRepository;
    @Autowired
    private BusinessLogService businessLogService;
    @Autowired
    private ReasonMapper reasonMapper;

    @Autowired
    private ProductionRequirementItemsService productionRequirementItemsService;

    @Autowired
    private ProductOrderDetailService productOrderDetailService;

    @Autowired
    private QMSService qmsService;

    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    MailService mailService;
    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    MDMService mdmService;
    @Autowired
    WebSocketService webSocketService;

//    public ResponseEntity<CommonResponse> addReasonGrn(ReasonDTO reasonDTO, Integer type) {
//        if (StringUtils.isEmpty(reasonDTO.getContent())) {
//            return ResponseEntity.status(HttpStatus.OK)
//                .body(new CommonResponse()
//                    .result("400","Thông tin truyền vào không được để trống.", false));
//        }
//        GrnEntity grnEntity = grnRepository.findByGrnCode(reasonDTO.getGrnCode());
//        ImportRequestEntity importRequest
//            = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(grnEntity.getImportRequestCode()).get(0);
//        String message = "";
//        if (grnEntity == null) {
//            return ResponseEntity.status(HttpStatus.OK)
//                .body(new CommonResponse()
//                    .result("404","Phiếu nhập không tồn tại.", false));
//        } else {
//            if (grnEntity.getStatus() != 2) {
//                if (type == 1) {
//                    grnEntity.setStatus(3);
//                    message = "Từ chối phiếu nhập kho thành công.";
//                } else if (type == 2) {
//                    grnEntity.setStatus(0);
//                    importRequest.setStatus(5);
//                    message = "Thu hồi phiếu nhập kho thành công.";
//                }
//            } else return ResponseEntity.status(HttpStatus.OK)
//                .body(new CommonResponse()
//                    .result("404","Phiếu nhập đã được duyệt.", false));
//        }
//        importRequestRepository.save(importRequest);
//        grnRepository.save(grnEntity);
//        ReasonEntity reasonEntity = reasonMapper.toEntity(reasonDTO);
//        reasonEntity.setType(type);
//        reasonRepository.save(reasonEntity);
//        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success(message));
//    }

    @Transactional
    public ResponseEntity<CommonResponse> addReasonImportRequest(ReasonDTO reasonDTO, Integer type) throws JsonProcessingException {
        if (StringUtils.isEmpty(reasonDTO.getContent())) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse()
                    .result("400","Thông tin truyền vào không được để trống.", false));
        }
        ImportRequestEntity importRequestEntity = importRequestRepository
            .findByImportRequestCodeAndIsActiveTrue(reasonDTO.getImportRequestCode())
            .get(0);
        ImportRequestEntity importRequestEntityOld = importRequestEntity;
        String message = "";
        if (importRequestEntity == null) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse()
                    .result("404","Yêu cầu nhập không tồn tại.", false));
        } else {
            if (!importRequestEntity.getStatus().equals(Constants.IMPORT_REQUEST.STATUS_COMPLETE)) {
                if (type.equals(Constants.REASON.TYPE_REFUSE)) {
                    importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_REFUSE_IMPORT);
                    if (importRequestEntity.getImportType() == Constants.IMPORT_TYPE_PRODUCT) {
                        ItemEntity itemEntity =
                            itemRepository.findAllByImportRequestCodeAndIsActiveTrue(
                                importRequestEntity.getImportRequestCode()).get(0);
                    }
                    message = Message.REASON.IMPORT_REQUEST_REFUSE;

                    switch (importRequestEntity.getImportType()) {
                        case Constants.IMPORT_TYPE_PURCHASE -> webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_REFUSE_PO, importRequestEntity.getImportRequestCode());
                        case Constants.IMPORT_TYPE_PRODUCT -> webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_REFUSE_PRODUCT, importRequestEntity.getImportRequestCode());
                        case Constants.IMPORT_TYPE_SURPLUS_MATERIAL -> webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_REFUSE_SURPLUS, importRequestEntity.getImportRequestCode());
                        case Constants.IMPORT_TYPE_CONSIGNMENT -> webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_REFUSE_CONSIGNMENT, importRequestEntity.getImportRequestCode());
                        case Constants.IMPORT_TYPE_FAULT -> webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_REFUSE_RETURN, importRequestEntity.getImportRequestCode());
                        case Constants.IMPORT_TYPE_OTHER -> webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_REFUSE_OTHER, importRequestEntity.getImportRequestCode());
                        default -> throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.importType");
                    }
                } else if (type.equals(Constants.REASON.TYPE_REVOKE)) {
                    importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_DRAFT);
                    qmsService.callApiQmsDeleteIqcRequest(reasonDTO.getImportRequestCode());
                    message = Message.REASON.IMPORT_REQUEST_REVOKE;
                }
            } else return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse()
                    .result("400","Yêu cầu nhập đã được duyệt.", false));
        }
        importRequestRepository.save(importRequestEntity);
        ReasonEntity reasonEntity = reasonMapper.toEntity(reasonDTO);
        reasonEntity.setType(type);
        reasonRepository.save(reasonEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success(message));
    }

    /**
     * Thêm lý do cho yêu cầu xuất kho
     * @param reasonDTO - DTO gồm mã yêu cầu, nội dung từ chối
     * @param type - loại lý do: từ chối/thu hồi
     * @return
     */
    @Transactional
    public ResponseEntity<CommonResponse> addReasonExportRequest(ReasonDTO reasonDTO, Integer type) throws JsonProcessingException {
        if (StringUtils.isEmpty(reasonDTO.getContent())) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse()
                    .result("400","Thông tin truyền vào không được để trống.", false));
        }
        ExportRequestEntity exportRequestEntity = exportRequestRepository
            .findByExportRequestCodeAndIsActiveTrue(reasonDTO.getExportRequestCode());
        String message = "";
        if (exportRequestEntity == null) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse()
                    .result("404","Yêu cầu xuất không tồn tại.", false));
        } else {
            if (exportRequestEntity.getStatus() != Constants.EXPORT_REQUEST_STATUS_EXPORTING
            && exportRequestEntity.getStatus() != Constants.EXPORT_REQUEST_STATUS_DONE) {
                if (type.equals(Constants.REASON.TYPE_REFUSE)) {
                    exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_REFUSE);
                    message = "Từ chối yêu cầu xuất kho thành công.";
                } else if (type == Constants.REASON.TYPE_REVOKE) {
                    exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_DRAFT);
                    message = "Thu hồi yêu cầu xuất kho thành công.";
                }
            } else return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse()
                    .result("400","Yêu cầu xuất đã được duyệt.", false));
        }
        exportRequestRepository.save(exportRequestEntity);
        ReasonEntity reasonEntity = reasonMapper.toEntity(reasonDTO);
        reasonEntity.setType(type);
        reasonRepository.save(reasonEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success(message));
    }

    public ResponseEntity<CommonResponse> getReasonImportRequest(String input, Integer type) {
        if (StringUtils.isEmpty(input)) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().result("400", "Thông tin truyền vào không được để trống.", false));
        }
        if (reasonRepository.findByImportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(input, type).isEmpty()) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().message(""));
        }
        ReasonEntity reasonEntity = reasonRepository.findByImportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(input, type).get(0);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().data(reasonMapper.toDto(reasonEntity)));
    }

    public ResponseEntity<CommonResponse> getReasonExportRequest(String input, Integer type) {
        if (StringUtils.isEmpty(input)) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().result("400", "Thông tin truyền vào không được để trống.", false));
        }
        if (reasonRepository.findByExportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(input, type).isEmpty()) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().message(""));
        }
        ReasonEntity reasonEntity = reasonRepository.findByExportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(input, type).get(0);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().data(reasonMapper.toDto(reasonEntity)));
    }

//    public ResponseEntity<CommonResponse> getReasonGdn(String input, Integer type) {
//        if (StringUtils.isEmpty(input)) {
//            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().result("400", "Thông tin truyền vào không được để trống.", false));
//        }
//        ReasonEntity reasonEntity = reasonRepository.findByGdnCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(input, type);
//        if (gdnRepository.findByGdnCodeAndIsActiveTrue(input) == null) {
//            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().result("404","Phiếu xuất không tồn tại.", false));
//        }
//        if (reasonEntity == null) {
//            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().message(""));
//        }
//        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().data(reasonMapper.toDto(reasonEntity)));
//    }
}
