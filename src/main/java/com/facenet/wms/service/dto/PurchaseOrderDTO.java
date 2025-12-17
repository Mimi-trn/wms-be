package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderDTO {
    private Integer id;
    private LocalDate createdAt;
    private String createdBy;
    private LocalDate updatedAt;
    private Integer currency;
    private LocalDate documentAt;
    private Double exchangeRate;
    private String note;
    private String poCode;
    private String prCode;
    private Integer source;
    private Integer status;
    private Integer trackingStatus;
    private LocalDate deliveryAt;
    private Double discount;
    private Double tax;
    private String shipTo;
    private Integer shippingType;
    private String supplierAddress;
    private Boolean iqcCreated;
    private String vendorCode;
    private String vendorName;
    public Boolean isValid() {
            return this.source != null
            && this.status != null
            && this.deliveryAt != null
            && this.poCode != null
            && this.prCode != null
            && this.exchangeRate != null
            && this.currency != null
            && this.discount != null
            && this.tax != null
            && this.exchangeRate >= 0
            && this.tax >= 0;
    }
}
