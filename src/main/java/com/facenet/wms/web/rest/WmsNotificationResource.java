package com.facenet.wms.web.rest;

import com.facenet.wms.service.WmsNotificationService;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "api/notification")
public class WmsNotificationResource {

    @Autowired
    WmsNotificationService wmsNotificationService;

    @GetMapping("")
    public ResponseEntity<?> getNotification() {
        return wmsNotificationService.getNotification();
    }

    @GetMapping("/all/isRead")
    public CommonResponse updateAllNotificationListToIsReadByUsername() {
        return wmsNotificationService.updateAllByUsernameToIsRead();
    }

    @GetMapping("/isRead")
    public ResponseEntity<?> updateNotiToIsRead(@RequestParam(value = "id") Integer id) {
        return wmsNotificationService.updateToIsRead(id);
    }

    @DeleteMapping("")
    public CommonResponse deleteNotificationList(@RequestBody List<Integer> idList) {
        return wmsNotificationService.deleteById(idList);
    }
}
