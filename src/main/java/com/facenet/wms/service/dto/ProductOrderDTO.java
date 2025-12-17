package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ProductOrderDTO {
    private Integer id;
    private String mrpPoId;
    private String productOrderCode;
    private String customerId;
    private String customerCode;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String customerAddress;
    private String productOrderType;
    private Instant orderDate;
    private Instant orderDate2;
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private String saleId;
    private String saleName;
    private Integer priority;
    private Integer status;
    private Integer whStatus;
    private String note;
    private String externalPo;
    private String state;
    private String type;
    private String warehouseList;
    private String forecastName;
    private String forecastSource;
    private String forecastMode;
    private String forecastLandMark;
    @QueryProjection
    public ProductOrderDTO(Integer id, String productOrderCode, String customerCode, String customerName, String customerPhone, String address, Integer whStatus, String note, Instant deliveryAt, Instant orderDate) {
        this.id = id;
        this.productOrderCode = productOrderCode;
        this.customerCode = customerCode;
        this.whStatus = whStatus;
        this.note = note;
        this.deliveryAt = deliveryAt;
        this.orderDate = orderDate;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerAddress = address;
    }

}
