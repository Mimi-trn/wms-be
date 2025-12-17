package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class WarningDTO {
    private Integer id;
    private String warningCode;
    private String content;
    private Integer warningType;
    private Integer status;
    private Boolean isRead;
    private Instant createdAt;
    private String createdAtStr;
    private Instant createdAt2;

    @QueryProjection
    public WarningDTO(Integer id, String warningCode, String content, Integer warningType, Integer status, Boolean isRead, Instant createdAt) {
        this.id = id;
        this.warningCode = warningCode;
        this.content = content;
        this.warningType = warningType;
        this.status = status;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }
}
