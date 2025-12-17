package com.facenet.wms.service.dto;

import lombok.*;

import java.sql.Timestamp;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ApsSellOrderWorkOrderDTO {
    private Long id;
    private Long soProductId;
    private Long quantity;
    private Long orderQuantity;
    private Timestamp startTime;
    private Timestamp endTime;
    private String soCode;
    private String customerName;
    private Integer status;

}
