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
public class SearchImportRequestDTO {

    private String code;

    private Integer importType;

    private String warehouseCode;

    private String poCode;

    private String woCode;

    private String soCode;

    private String createdBy;

    private LocalDate[] createdAt;

    private String invoiceCode;

    private Integer status;

    private String shipper;

    private String note;

    private String consignmentContractCode;

    private String returnReceiptCode;

    private LocalDate[] updatedAt;

    private LocalDate[] deliveryAt;

    private Integer numberOfWarehouse;
}
