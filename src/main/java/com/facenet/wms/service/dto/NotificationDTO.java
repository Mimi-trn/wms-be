package com.facenet.wms.service.dto;

import lombok.*;

import java.time.Instant;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDTO {
    private Integer id;
    private String heading;
    private String functionCode;
    private String message;
    private Boolean isRead;
    private Integer type;
    private String receiver;
    private Boolean isActive;
    private String createdBy;
    private Instant createdAt;
    private String creator;
}
