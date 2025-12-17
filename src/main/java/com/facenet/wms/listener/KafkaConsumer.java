package com.facenet.wms.listener;

import com.facenet.wms.service.WmsNotificationService;
import com.facenet.wms.service.WebSocketService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Iterator;


@Service
public class KafkaConsumer {
    private static final ObjectMapper mapper = new ObjectMapper();
    private final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);
    @Autowired
    WebSocketService webSocketService;
    @Autowired
    private WmsNotificationService wmsNotificationService;
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

//    @KafkaListener(topics = "${producer.kafka.topic-name}", groupId = "wms-mks-consumer", containerFactory = "kafkaListenerContainerFactory")
//    public void listenSender(String data) {
//        log.info(data);
//        Notification notification = Utils.gson.fromJson(data, Notification.class);
//        NotificationDTO notificationDTO = NotificationDTO.builder()
//            .functionCode(notification.getCode())
//            .heading(notification.getContent())
//            .createdBy(notification.getUserId())
//            .build();
//        webSocketService.sendNotificationToUser(notification);
////        webSocketService.sendNotificationByTopic(notificationDTO);
//    }


//        private List<String> getUsersbyRole(String roleName) {
//            RealmResource realmResource = keycloak.realm(realm);
//            RoleResource roleResource = realmResource.roles().get(roleName);
//
//            // Get users in the specified role
//            List<UserRepresentation> usersInRole = roleResource.getUserMembers();
//            List<String> users = usersInRole.stream().map(UserRepresentation::getUsername).collect(Collectors.toList());
//            return users;
//        }

    /**
     * Convert json to Object
     *
     * @param json  String json value
     * @param clazz Instances of the class
     * @param <T>   Object Class
     * @return Object class
     */
    private <T> T fromJson(String json, Class<T> clazz) {
        try {
            return mapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Mapper field from ObjectJson to json to String template
     *
     * @param jsonString
     * @param templateText
     * @return
     */
    public String mapObjectToJsonToTemplate(String jsonString, String templateText) {
        try {
            // Convert object to JSON
            ObjectMapper objectMapper = new ObjectMapper();
            // Map JSON to template
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            Iterator<String> fieldNames = jsonNode.fieldNames();
            while (fieldNames.hasNext()) {
                String fieldName = fieldNames.next();
                String placeholder = "{{" + fieldName + "}}";
                JsonNode field = jsonNode.get(fieldName);
                String value = field.toString(); // Convert JsonNode to string
                templateText = templateText.replace(placeholder, value.replaceAll("\"", ""));
            }
            return templateText;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
