package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WmsImportRequestDTO {

    private Integer id;
    private String importRequestCode;
    private Integer importType;
    private String warehouseCode;
    private String warehouseName;
    private String poCode;
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private String shipper;
    private String consignmentContractCode;
    private String customerCode;
    private String customerName;
    private String customerAddress;
    private String customerPhone;
    private Instant contractCreatedAt;
    private Instant contractCreatedAt2;
    private Integer numberOfWarehouse;
    private String returnReceiptCode;
    private String soCode;
    //**********************************
    //Work Order
    private String woCode;
    private Instant startAt;
    private Instant startAt2;
    private Instant endAt;
    private Instant endAt2;
    private Instant createdAt;
    private Instant createdAt2;
    private String createdBy;
    private Instant updatedAt;
    private Instant updatedAt2;
    private String updatedBy;
    private String note;
    private Integer totalLotNumber;
    private Integer status;
    private String iqcRequestCode;
    private Integer iqcStatus;
    private String qcCount;
    private Instant requestExpirationDate;
    private Instant requestExpirationDate2;
    private Integer requestId;
    private String sellOrderProduct;
    private String productCode;
    private String productName;
    private String vendorCode;
    private String vendorName;
    private String importTypeId;
    private String bplName;

    @QueryProjection
    public WmsImportRequestDTO(
        Integer id,
        String importRequestCode,
        Integer importType,
        //String warehouseCode,
        String poCode,
        Instant deliveryAt,
        String shipper,
        String consignmentContractCode,
        //        String customerCode,
        //        String customerName,
        //        String customerAddress,
        //        String customerPhone,
        Instant contractCreatedAt,
        Integer numberOfWarehouse,
        String returnReceiptCode,
        String soCode,
        String woCode,
        Instant startAt,
        Instant endAt,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String note,
        Integer status,
        Integer totalLotNumber,
        Instant requestExpirationDate,
        String productCode,
        String productName,
        String customerName,
        String vendorName,
        String importTypeId,
        String bplName
    ) {
        this.id = id;
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        //this.warehouseCode = warehouseCode;
        this.poCode = poCode;
        this.deliveryAt = deliveryAt;
        this.shipper = shipper;
        this.consignmentContractCode = consignmentContractCode;
        //        this.customerCode = customerCode;
        //        this.customerName = customerName;
        //        this.customerAddress = customerAddress;
        //        this.customerPhone = customerPhone;
        this.contractCreatedAt = contractCreatedAt;
        this.numberOfWarehouse = numberOfWarehouse;
        this.returnReceiptCode = returnReceiptCode;
        this.soCode = soCode;
        this.woCode = woCode;
        this.startAt = startAt;
        this.endAt = endAt;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.note = note;
        this.status = status;
        this.totalLotNumber = totalLotNumber;
        this.requestExpirationDate = requestExpirationDate;
        this.productCode = productCode;
        this.productName = productName;
        this.customerName = customerName;
        this.vendorName = vendorName;
        this.importTypeId = importTypeId;
        this.bplName = bplName;
    }

}
