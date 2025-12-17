package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApsSellOrderDTO extends BaseDynamicDTO {
    private Long id;
    private String soCode;
    private String customerCode;
    private String customerName;
    private Long totalQuantity;
    private Timestamp endDate;
    private Timestamp orderDate;
    private Timestamp deliveryDate;
    private Integer status;
    private String responsibleBy;
    private Integer priority;
    private String note;
    private String createdBy;
    private String deletedBy;
    private String updatedBy;
    private Instant createdAt;
    private Instant deletedAt;
    private Instant updatedAt;
}
