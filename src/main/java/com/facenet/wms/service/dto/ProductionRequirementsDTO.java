package com.facenet.wms.service.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ProductionRequirementsDTO {
    private Integer id;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;
    private String cardName;
    private String customer;
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private Instant endAt;
    private Boolean isActive;
    private String poNumber;
    private Integer priority;
    private String productionCode;
    private Integer quantityRequirement;
    private String salesOrderCode;
    private String sender;
    private Instant startAt;
    private Integer status;
    private Integer totalQuantity;
    private Integer techFormId;
    private Integer bomBcId;
    private String productCode;
    private Instant deletedAt;
    private Instant deletedAt2;
    private String deteledBy;
    private String customerCode;
}
