package com.facenet.wms.service;

import com.facenet.notification.kafkaproducer.model.Notification;
import com.facenet.notification.kafkaproducer.model.NotificationOptionSend;
import com.facenet.notification.kafkaproducer.model.NotificationType;
import com.facenet.wms.domain.NotificationEntity;
import com.facenet.wms.domain.NotificationParamEntity;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.NotificationParamRepository;
import com.facenet.wms.repository.NotificationRepository;
import com.facenet.wms.security.AuthoritiesConstants;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.NotificationDTO;
import com.facenet.wms.service.mapper.NotificationMapper;
import com.facenet.wms.service.utils.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;
import liquibase.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebSocketService {

    private final Logger log = LoggerFactory.getLogger(WebSocketService.class);
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private NotificationParamRepository notificationParamRepository;
    @Autowired
    private WmsNotificationService wmsNotificationService;
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private KeycloakService keycloakService;
    @Autowired QMSService qmsService;
//    /**
//     * Gửi notify đến người dùng thông qua topic
//     *
//     * @param title
//     * @param content
//     * @param userName chọn topic để gửi
//     */
//    public void sendNotificationByTopic(String title, String content, String userName) {
//
//        log.info("sendNotificationByTopic");
//        String topic = "/topic/" + userName;
//        log.info(topic);
//        NotificationDTO notification = NotificationDTO.builder()
//            .heading(title)
//            .build();
//        notification.setContext(content);
//        notification.setTitle(title);
//        messagingTemplate.convertAndSend(topic, notification);
//        log.info("sendNotificationByTopic successfully sent notification");
//    }

    //TODO: Từ function code => lấy ra tên chức năng => lấy mẫu nội dung
    // Lấy bộ phận => nhét nội dung DONE
    // Từ content DONE => lấy ra mã đối tượng => nhét vào message DONE
    // Từ content lấy ra heading DONE
    // Lấy danh sách user trong group => lưu noti DONE

    public void sendNotificationToUser(Notification notification) {
        NotificationParamEntity param = notificationParamRepository
            .findNotificationParamEntityByFunctionNameAndIsActiveTrue(notification.getCode());
        String affectedObject = WmsNotificationService.getObjectFromNotification(notification.getContent());
        String heading = WmsNotificationService.getHeaderFromNotification(notification.getContent());
//        if (param == null || notificationDTO == null) {
//            throw new CustomException(HttpStatus.NOT_FOUND, NOTIFICATION_NOT_FOUND);
//        }
        if (param != null) {
            List<String> roleList = StringUtil.splitAndTrim(param.getGroupReceiver(), ",");
            List<String> userList;
            String message;
            String topic;
            NotificationEntity notificationEntity;
            for (String role : roleList) {
                userList = keycloakService.getUsersInRole(role);
                message = wmsNotificationService.InitializeMessage(role, affectedObject, notification.getCode());
                if (role.equals(AuthoritiesConstants.WAREHOUSE_STAFF)) {
                    if (heading.equals(NotificationEnum.WMS_GRN_CREATE_OTHER)) {
                        heading = Constants.NOTIFICATION.STORAGE_REQUEST_HEADING;
                    } else if (heading.equals(NotificationEnum.WMS_GDN_CREATE_OTHER)) {
                        heading = Constants.NOTIFICATION.PICKUP_REQUEST_HEADING;
                    }
                }
                NotificationDTO notificationDTO = NotificationDTO.builder()
                    .heading(heading)
                    .isRead(false)
                    .isActive(true)
                    .createdBy(notification.getUserId())
                    .message(message)
                    .build();
                for (String user : userList) {
                    topic = "/topic/" + user;
                    notificationDTO.setReceiver(user);
                    notificationEntity = notificationRepository.save(notificationMapper.toEntity(notificationDTO));
                    messagingTemplate.convertAndSend(topic, notificationEntity);
                    System.err.println("************* " + topic + "   " + notificationEntity);
                }
//            notificationDTO.setUserId(user);
//            apsNotificationService.saveNotification(notificationDTO);
            }
        }
    }

    public void sendNotifyToGroup(String notificationCode, String notificationContent) throws JsonProcessingException {
        Notification notification = new Notification();
        NotificationParamEntity itemEntity = new NotificationParamEntity();
        System.err.println(notificationCode);
        System.err.println(notificationContent);
        notification.setUserId(SecurityUtils.getCurrentUserLogin().get());
        notification.setCode(notificationCode);
        notification.setId(1L);
        notification.setTenantId("abc");
        notification.setContent(notificationContent);
        notification.setType(NotificationType.INFO);
        notification.setOptionSend(NotificationOptionSend.SEND_USER);
        sendNotificationToUser(notification);
    }

    public void sendNotifyToGroupV2(NotificationEnum notificationEnum, String affectedObject) throws JsonProcessingException {
        Notification notification = new Notification();
        NotificationParamEntity itemEntity = new NotificationParamEntity();
        System.err.println(notificationEnum.name());
        System.err.println(notificationEnum.getId() + affectedObject);
        notification.setUserId(SecurityUtils.getCurrentUserLogin().get());
        notification.setCode(notificationEnum.name());
        notification.setId(1L);
        notification.setTenantId("abc");
        notification.setContent(notificationEnum.getId() + affectedObject);
        notification.setType(NotificationType.INFO);
        notification.setOptionSend(NotificationOptionSend.SEND_USER);
        try {
            sendNotificationToUser(notification);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
