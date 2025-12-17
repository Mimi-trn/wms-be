package com.facenet.wms.service;

import com.facenet.notification.kafkaproducer.model.Notification;
import com.facenet.notification.kafkaproducer.model.NotificationOptionSend;
import com.facenet.notification.kafkaproducer.model.NotificationType;
import com.facenet.notification.kafkaproducer.service.NotificationService;
import com.facenet.wms.domain.GdnEntity;
import com.facenet.wms.domain.NotificationEntity;
import com.facenet.wms.domain.NotificationParamEntity;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.security.AuthoritiesConstants;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.NotificationDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.NotificationResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.NotificationMapper;
import com.facenet.wms.service.utils.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@EnableAsync
public class WmsNotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    SimpMessagingTemplate simpMessagingTemplate;
    @Autowired
    NotificationService notificationService;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private GrnRepository grnRepository;
    @Autowired
    private GdnRepository gdnRepository;
    @Autowired
    private ImportRequestRepository importRequestRepository;
    @Autowired
    private ExportRequestRepository exportRequestRepository;
    @Autowired
    private NotificationParamRepository notificationParamRepository;
    @Autowired
    private ConsignmentContractRepository consignmentContractRepository;

    public ResponseEntity<?> getNotification() {
        List<NotificationDTO> notificationList = notificationMapper.toDto(notificationRepository.findAllByReceiverAndIsActiveIsTrueOrderByCreatedAtDesc(SecurityUtils.getCurrentUserLogin().get()));
        long dataCount = notificationList.stream().filter(notificationDTO -> notificationDTO.getIsActive() == true).count();
        long notReadCount = notificationList.stream().filter(notificationDTO -> notificationDTO.getIsRead() == false).count();
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                new NotificationResponse<List<NotificationDTO>>()
                    .dataCount(dataCount)
                    .isNotReadDataCount(notReadCount)
                    .success()
                    .data(notificationList)
            );
    }

    public ResponseEntity<?> updateToIsRead(Integer id) {
        if (id == null) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "Invalid Request, please check your parameters", false));
        }
        NotificationEntity notification = notificationRepository.findByIdAndIsActiveTrue(id);
        notification.setIsRead(true);
        notificationRepository.save(notification);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success().data(notificationMapper.toDto(notification)));
    }

    public CommonResponse updateAllByUsernameToIsRead() {
        String username = SecurityUtils.getCurrentUserLogin().get();
        List<NotificationEntity> list = notificationRepository.findAllByReceiverIgnoreCaseAndIsActiveTrueOrderByCreatedAtDesc(username);
        list.forEach(item -> {
            if (!item.getIsRead()) {
                item.setIsRead(true);
            }
        });
        notificationRepository.saveAll(list);
        return new CommonResponse<>().data(list).success();
    }
    public CommonResponse deleteById(List<Integer> idList) {
        List<NotificationEntity> list = new ArrayList<>();
        for (Integer id : idList) {
            NotificationEntity entity = notificationRepository.findById(id).orElse(null);
            if (entity != null) {
                entity.setIsActive(false);
                notificationRepository.save(entity);
            } else {
                throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
            }
        }
        return new CommonResponse<>().success();
    }

//    public ResponseEntity<?> deleteNotificationList(NotificationRequest notificationRequest) {
//        if (!notificationRequest.isValid()) {
//            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "No notification exist", false));
//        }
//        Integer firstIndex = notificationRequest.getFirstIndex();
//        List<NotificationEntity> notificationList;
//        if (!SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.ADMIN)) {
//            if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.BUYER)) {
//                notificationList =  notificationRepository.findAllByIdAndTypeSmallerThanFirst(firstIndex, 1);
//            } else if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.SALER)) {
//                notificationList =  notificationRepository.findAllByIdAndTypeSmallerThanFirst(firstIndex, 2);
//            } else if (SecurityUtils.isCurrentUserInGroup(AuthoritiesConstants.KEEPER)) {
//                notificationList =  notificationRepository.findAllByIdAndTypeSmallerThanFirst(firstIndex, 3);
//            } else {
//                notificationList =  notificationRepository.findAllByIdAndTypeSmallerThanFirst(firstIndex, 4);
//            }
//        } else {
//            notificationList =  notificationRepository.findAllByIdSmallerThanFirst(firstIndex);
//        }
//        for (NotificationEntity notification : notificationList) {
//            notification.setIsActive(false);
//        }
//        notificationRepository.saveAll(notificationList);
//        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("delete Notification success"));
//    }

    public static String getHeaderFromNotification(String content) {
        return content.substring(0,
            content.lastIndexOf(":"));
    }

    public static String getObjectFromNotification(String content) {
        return content.substring(
            content.lastIndexOf(":") + 1);
    }

    //TODO Bổ sung nội dung thông báo
    public String InitializeMessage(String group, String affectedObject, String functionCode) {
        System.err.println("*********************" + functionCode);
        String openingMessage = "";
        String creator = SecurityUtils.getCurrentUserLogin().get();
        if (!group.isEmpty()) {
             openingMessage = "<b><i>Kính gửi</i></b>: " + NotificationEnum.valueOf(group.trim()).getId() + " </br> ";
        }
        if (functionCode.contains(Constants.NOTIFICATION.IQC_CREATE)) {
        } else if (functionCode.contains(Constants.NOTIFICATION.IQC_QC)) {
            return openingMessage + "Yêu cầu nhập kho <a href=\"./manage-warehouse-receipt/required-receipt-warehouse/view-detail-import-request/" + affectedObject + "\"><u>" + affectedObject + "</u></a> đã được IQC. Anh chị vui lòng kiểm tra thông tin để yêu cầu nhập kho hoặc xử lý đơn hàng sớm nếu có hàng lỗi. </br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.IMPORT_REQUEST_CREATE)) {
                if(creator.equals("integration_aps")) {return "Hoàn thành Final, có yêu cầu nhập kho TP/BTP mới" + openingMessage + creator + " đã gửi yêu cầu nhập kho<a href=\"./manage-warehouse-receipt/required-receipt-warehouse/view-detail-import-request/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin yêu cầu để nhập kho.</br></br>Trân trọng!";}
                return openingMessage + creator + " đã gửi yêu cầu nhập kho <a href=\"./manage-warehouse-receipt/required-receipt-warehouse/view-detail-import-request/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin yêu cầu để nhập kho.</br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.GRN_CREATE)) {
            if (group.equals(AuthoritiesConstants.WAREHOUSE_STAFF)) {
                return openingMessage + creator + " đã tạo yêu cầu lưu kho <a href=\"./manage-warehouse-receipt/good-receipt-note/view-GRN/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin và tiến hành lưu kho. </br></br>Trân trọng!";
            } else {
                String grnCode = affectedObject;
                String importRequestCode = grnRepository.findByGrnCode(grnCode).getImportRequestCode();
                return openingMessage + creator + " đã tạo phiếu nhập kho <a href=\"./manage-warehouse-receipt/good-receipt-note/view-GRN/" + grnCode + "\"><u>" + grnCode + "</u></a> từ yêu cầu nhập kho <a href=\"./manage-warehouse-receipt/required-receipt-warehouse/view-detail-import-request/" + importRequestCode + "\"><u>" + importRequestCode + "</u></a>. Anh chị vui lòng theo dõi thông tin và tiến hành lưu kho. </br></br>Trân trọng!";
            }
        } else if (functionCode.contains(Constants.NOTIFICATION.GDN_CREATE)) {
            if (group.equals(AuthoritiesConstants.WAREHOUSE_STAFF)) {
                return openingMessage + creator + " đã tạo yêu cầu lấy hàng <a href=\"./export/list-GDN/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin và tiến hành lấy hàng. </br></br>Trân trọng!";
            } else {
                String gdnCode = affectedObject;
                GdnEntity gdnEntity = gdnRepository.findByGdnCodeAndIsActiveTrue(gdnCode);
                String exportRequestCode = gdnEntity.getExportRequestCode();
                String deliveryDate = gdnEntity.getDeliveryAt() == null ? "đã hẹn giao hàng" : DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault()).format(gdnEntity.getDeliveryAt());
                return openingMessage + creator + " đã tạo phiếu xuất kho <a href=\"./export/list-GDN/" + gdnCode + "\"><u>" + gdnCode + "</u></a> từ yêu cầu xuất kho <a href=\"./export/list-request-export/" + exportRequestCode + "\"><u>" + exportRequestCode + "</u></a>. Vui lòng bố trí nhận hàng vào ngày " + deliveryDate + ". </br></br>Trân trọng!";
            }
        } else if (functionCode.contains(Constants.NOTIFICATION.CONTRACT_CREATE)) {
            return openingMessage + creator + " đã tạo hợp đồng ký gửi mới <a href=\"./manage-info/list-contract/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin hợp đồng ký gửi để sắp xếp nhập kho. </br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.WO_ISSUE)) {
            return openingMessage + "Lệnh sản xuất <a href=\"./manage-info/list-wo/" + affectedObject + "\"><u>" + affectedObject + "</u></a> đang chờ lĩnh nguyên vật liệu. Anh chị vui lòng theo dõi thông tin lệnh sản xuất để tiến hành xuất kho sản xuất. </br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.EXPORT_REQUEST_CREATE)) {
            return openingMessage + creator + " đã gửi yêu cầu xuất kho <a href=\"./export/list-request-export/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin yêu cầu để tiến hành xuất kho. </br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.IMPORT_REQUEST_REFUSE)) {
            return openingMessage + creator + "đã từ chối yêu cầu nhập kho <a href=\"./manage-warehouse-receipt/required-receipt-warehouse/view-detail-import-request/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin và xử lý yêu cầu nhập kho sớm. </br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.EXPORT_REQUEST_REFUSE)) {
            return openingMessage + creator + " đã từ chối yêu cầu xuất kho <a href=\"./export/list-request-export/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin và xử lý yêu cầu xuất kho sớm. </br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.PICKUP_REQUEST_COMPLETE)) {
            return openingMessage + "Yêu cầu lấy hàng <a href=\"./export/list-GDN/" + affectedObject + "\"><u>" + affectedObject + "</u></a> đã được hoàn thành. Anh chị vui lòng theo dõi thông tin yêu cầu lấy hàng và tiến hành xử lý nếu có sai sót. </br></br>Trân trọng!";
        } else if (functionCode.contains(Constants.NOTIFICATION.PO_CREATE)) {
            return openingMessage + creator + "đã tạo PO mới <a href=\"./manage-info/manage-list-po/" + affectedObject + "\"><u>" + affectedObject + "</u></a>. Anh chị vui lòng theo dõi thông tin PO để sắp xếp nhập kho. </br></br>Trân trọng!";
        }
        return openingMessage;
    }

    public void sendNotifyToGroup(String notificationCode, String notificationContent) throws JsonProcessingException {
        Notification notification = new Notification();
        NotificationParamEntity itemEntity = new NotificationParamEntity();
        String item = "1234";
        System.err.println(notificationCode);
        System.err.println(notificationContent);
        notification.setUserId(SecurityUtils.getCurrentUserLogin().get());
        notification.setCode(notificationCode);
        notification.setId(1L);
        notification.setTenantId("abc");
        notification.setContent(notificationContent);
        notification.setType(NotificationType.INFO);
        notification.setOptionSend(NotificationOptionSend.SEND_USER);
        notificationService.send(notification, item);
    }

    public void createNotification(String notificationCode, String notificationContent) throws JsonProcessingException {
        NotificationParamEntity param = notificationParamRepository
            .findNotificationParamEntityByFunctionNameAndIsActiveTrue(notificationCode);
        String affectedObject = WmsNotificationService.getObjectFromNotification(notificationContent);
        String heading = WmsNotificationService.getHeaderFromNotification(notificationContent);
        List<String> roleList = List.of(param.getGroupReceiver().split(","));
    }
    @Scheduled(cron = "0 0 0 * * ?")
    @Async
    public void deleteOldNotification(){
        List<NotificationEntity> list = notificationRepository.getOldNotificationList();
        list.forEach(item -> {
            item.setIsActive(false);
        });
        notificationRepository.saveAll(list);
    }
}
