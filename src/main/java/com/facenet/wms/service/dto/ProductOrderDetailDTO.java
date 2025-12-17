package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.*;

import java.time.Instant;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ProductOrderDetailDTO {
    private Integer id;
    private String productCode;
    private String productOrderCode;
    private String productName;
    private String description;
    private String uom;
    private Double quantity;
    private Double holdQuantity;
    private Instant orderDate;
    private Instant deliveryAt;
    private String supplyType;
    private Integer priority;
    private String bomVersion;
    private Integer bomStatus;
    private Integer status;
    private String note;
    private Integer itemIndex;
    private Integer materialChildrenCount;
    @QueryProjection
    public ProductOrderDetailDTO(Integer id, String note, String productCode, String productName, Double quantity, String description, String uom, Double holdQuantity, String productOrderCode) {
        this.id = id;
        this.note = note;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.description = description;
        this.uom = uom;
        this.holdQuantity = holdQuantity;
        this.productOrderCode = productOrderCode;
    }
}
