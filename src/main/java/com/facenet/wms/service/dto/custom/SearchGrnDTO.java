package com.facenet.wms.service.dto.custom;

import java.time.Instant;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SearchGrnDTO {

    private String grnCode;
    private String importRequestCode;
    private Integer importType;
    private String warehouseCode;
    private String poCode;
    private String invoiceCode;
    private String woCode;
    private String consignmentContractCode;
    private String customerCode;
    private String returnReportCode;
    private String soCode;
    private Integer status;
    private String shipper;
    private String note;
    private String createdBy;
    private Instant[] createdAt;
    private Instant[] updatedAt;
    private String updatedBy;
    private LocalDate[] deliveryAt;
    private String approverName;
    private String approverCode;
    private String customerAddress;
    private String customerPhoneNumber;
    private LocalDate[] contractCreatedAt;
}
