package com.facenet.wms.service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    private Integer firstIndex;
    private Integer dataCount;

    public Boolean isValid() {
        return firstIndex != null && dataCount >= 0;
    }
}
