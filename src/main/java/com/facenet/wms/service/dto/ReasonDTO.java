package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReasonDTO {
    private String grnCode;
    private String importRequestCode;
    private String exportRequestCode;
    private String gdnCode;
    private Integer type;
    private String content;
    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;
    private String updatedBy;
}
