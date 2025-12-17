package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
//@JsonInclude(JsonInclude.Include.NON_NULL)
public class GrnDTO {
    private Integer id;
    private String grnCode;
    private String importRequestCode;
    private Integer importType;
    private String warehouseCode;
    private String poCode;
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private String shipper;
    private String consignmentContractCode;
    private String customerCode;
    private String customerAddress;
    private String customerPhone;
    private Instant contractCreatedAt;
    private Instant contractCreatedAt2;
    private Integer numberOfWarehouse;
    private String returnReceiptCode;
    private String woCode;
    private Instant createdAt;
    private Instant createdAt2;
    private String createdBy;
    private Instant updatedAt;
    private Instant updatedAt2;
    private String updatedBy;
    private String note;
    private Integer status;
    private String approverName;
    private String approverCode;
    private Instant importAt;
    private Instant importAt2;
    private String inventoryFormCode;
    private Integer importStatus;
    private String customerName;
    private String soCode;
    private String productCode;
    private String productName;
    @JsonInclude
    private String supplier;
    private String importTypeId;
    private String vendorCode;
    private String vendorName;
    private String bplName;
    private Instant docDate;
    private Instant postDate;

    // grn detail
    @QueryProjection
    public GrnDTO(
        Integer id,
        String grnCode,
        String importRequestCode,
        Integer importType,
        String warehouseCode,
        String poCode,
        Instant deliveryAt,
        String shipper,
        String consignmentContractCode,
        String customerCode,
        String customerName,
        String customerAddress,
        String customerPhone,
        Instant contractCreatedAt,
        String returnReceiptCode,
        String soCode,
        String woCode,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String note,
        Integer status,
        String approverCode,
        String approverName,
        Instant importAt,
        Integer importStatus,
        String productCode,
        String productName,
        String importTypeId,
        String vendorCode,
        String vendorName,
        String bplName,
        Instant docDate,
        Instant postDate
    ) {
        this.id = id;
        this.grnCode = grnCode;
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        this.warehouseCode = warehouseCode;
        this.poCode = poCode;
        this.deliveryAt = deliveryAt;
        this.shipper = shipper;
        this.consignmentContractCode = consignmentContractCode;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.customerPhone = customerPhone;
        this.contractCreatedAt = contractCreatedAt;
        this.returnReceiptCode = returnReceiptCode;
        this.soCode = soCode;
        this.woCode = woCode;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.note = note;
        this.status = status;
        this.approverCode = approverCode;
        this.approverName = approverName;
        this.importAt = importAt;
        this.importStatus = importStatus;
        this.productCode = productCode;
        this.productName = productName;
        this.importTypeId = importTypeId;
        this.vendorCode = vendorCode;
        this.vendorName = vendorName;
        this.bplName = bplName;
        this.docDate = docDate;
        this.postDate = postDate;
    }

}
