package com.facenet.wms.service.dto.custom;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SearchPODTO {

    private LocalDate[] createdAt;
    private String createdBy;
    private LocalDate[] updatedAt;
    private Integer currency;
    private LocalDate[] documentAt;
    private Double exchangeRate;
    private String note;
    private String poCode;
    private String prCode;
    private Integer source;
    private Integer status;
    private LocalDate[] deliveryAt;
    private Double discount;
    private Double tax;
    private String shipTo;
    private Integer shippingType;
    private String supplierAddress;
}
