package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GdnDTO {

    private Integer id;
    private String gdnCode;
    private String exportRequestCode;
    private Integer exportType;
    private String warehouseCode;
    //***************************
    //Thông tin xuất kho sản xuất
    private String woCode;
    private Instant startAt;
    private Instant startAt2;
    private Instant endAt;
    private Instant endAt2;
    //***************************
    //Thông tin xuất kho thành phẩm
    private String customerCode;
    private String customerAddress;
    private String customerPhone;
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private String approverName;
    private String approverCode;
    private Integer status;
    private String note;
    private Instant createdAt;
    private Instant createdAt2;
    private String createdBy;
    private Instant updatedAt;
    private Instant updatedAt2;
    private String inventoryFormCode;
    private String lotId;
    private Integer lotNumber;
    private String receiverCode;
    private String receiverName;
    private String shipperCode;
    private String shipperName;
    private Integer exportStatus;
    private Instant exportAt;
    private Instant exportAt2;
    private String customerName;
    private String soCode;
    private String productCode;
    private String productName;
    private String exportTypeId;
    private String productType;
    private String bplName;
    private Instant docDate;
    private Instant postDate;

    // getGdnDetail; getGdnDetailV2
    @QueryProjection
    public GdnDTO(
        Integer id,
        String gdnCode,
        String exportRequestCode,
        Integer exportType,
        String warehouseCode,
        String woCode,
        Instant startAt,
        Instant endAt,
        String customerCode,
        String customerName,
        String customerAddress,
        String customerPhone,
        String approverName,
        String approverCode,
        Integer status,
        String note,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String lotId,
        Integer lotNumber,
        String receiverCode,
        String receiverName,
        String shipperCode,
        String shipperName,
        Instant deliveryAt,
        Integer exportStatus,
        Instant exportAt,
        String soCode,
        String productCode,
        String productName,
        String exportTypeId,
        String productType,
        String bplName,
        Instant docDate,
        Instant postDate
    ) {
        this.id = id;
        this.gdnCode = gdnCode;
        this.exportRequestCode = exportRequestCode;
        this.exportType = exportType;
        this.warehouseCode = warehouseCode;
        this.woCode = woCode;
        this.startAt = startAt;
        this.endAt = endAt;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.customerPhone = customerPhone;
        this.approverName = approverName;
        this.approverCode = approverCode;
        this.status = status;
        this.note = note;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.lotId = lotId;
        this.lotNumber = lotNumber;
        this.receiverCode = receiverCode;
        this.receiverName = receiverName;
        this.shipperCode = shipperCode;
        this.shipperName = shipperName;
        this.deliveryAt = deliveryAt;
        this.exportStatus = exportStatus;
        this.soCode = soCode;
        this.productCode = productCode;
        this.productName = productName;
        this.exportTypeId = exportTypeId;
        this.productType = productType;
        this.bplName = bplName;
        this.docDate = docDate;
        this.postDate = postDate;
    }

    // getAll
    @QueryProjection
    public GdnDTO(
        Integer id,
        String gdnCode,
        String exportRequestCode,
        Integer exportType,
        String warehouseCode,
        String woCode,
        Instant startAt,
        Instant endAt,
        String approverName,
        String approverCode,
        Integer status,
        String note,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String lotId,
        Integer lotNumber,
        String receiverCode,
        String receiverName,
        String shipperCode,
        String shipperName,
        Instant deliveryAt,
        Integer exportStatus,
        Instant exportAt,
        String soCode,
        String productCode,
        String productName,
        String exportTypeId,
        String productType,
        String customerName,
        String bplName,
        Instant docDate,
        Instant postDate
    ) {
        this.id = id;
        this.gdnCode = gdnCode;
        this.exportRequestCode = exportRequestCode;
        this.exportType = exportType;
        this.warehouseCode = warehouseCode;
        this.woCode = woCode;
        this.startAt = startAt;
        this.endAt = endAt;
        this.approverName = approverName;
        this.approverCode = approverCode;
        this.status = status;
        this.note = note;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.lotId = lotId;
        this.lotNumber = lotNumber;
        this.receiverCode = receiverCode;
        this.receiverName = receiverName;
        this.shipperCode = shipperCode;
        this.shipperName = shipperName;
        this.deliveryAt = deliveryAt;
        this.exportStatus = exportStatus;
        this.soCode = soCode;
        this.productCode = productCode;
        this.productName = productName;
        this.exportTypeId = exportTypeId;
        this.productType = productType;
        this.customerName = customerName;
        this.bplName = bplName;
        this.docDate = docDate;
        this.postDate = postDate;
    }

    //Phiếu sản xuất
    @QueryProjection
    public GdnDTO(
        Integer id,
        String gdnCode,
        String exportRequestCode,
        Integer exportType,
        String warehouseCode,
        String woCode,
        Instant startAt,
        Instant endAt,
        String approverName,
        String approverCode,
        Integer status,
        String note,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String lotId,
        Integer lotNumber,
        String receiverCode,
        String receiverName,
        String shipperCode,
        String shipperName,
        Instant deliveryAt,
        Integer exportStatus
    ) {
        this.id = id;
        this.gdnCode = gdnCode;
        this.exportRequestCode = exportRequestCode;
        this.exportType = exportType;
        this.warehouseCode = warehouseCode;
        this.woCode = woCode;
        this.startAt = startAt;
        this.endAt = endAt;
        this.receiverName = receiverName;
        this.approverName = approverName;
        this.approverCode = approverCode;
        this.status = status;
        this.note = note;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.lotId = lotId;
        this.lotNumber = lotNumber;
        this.receiverCode = receiverCode;
        this.shipperCode = shipperCode;
        this.shipperName = shipperName;
        this.deliveryAt = deliveryAt;
        this.exportStatus = exportStatus;
    }

    //Phiếu thành phẩm
    @QueryProjection
    public GdnDTO(
        Integer id,
        String gdnCode,
        String exportRequestCode,
        Integer exportType,
        String warehouseCode,
        String customerCode,
        String customerName,
        String customerAddress,
        String customerPhone,
        String approverName,
        String approverCode,
        Integer status,
        String note,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String lotId,
        Integer lotNumber,
        String receiverCode,
        String receiverName,
        String shipperCode,
        String shipperName,
        Instant deliveryAt,
        Integer exportStatus
    ) {
        this.id = id;
        this.gdnCode = gdnCode;
        this.exportRequestCode = exportRequestCode;
        this.exportType = exportType;
        this.warehouseCode = warehouseCode;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.customerPhone = customerPhone;
        this.approverName = approverName;
        this.approverCode = approverCode;
        this.status = status;
        this.note = note;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.lotId = lotId;
        this.lotNumber = lotNumber;
        this.receiverCode = receiverCode;
        this.receiverName = receiverName;
        this.shipperCode = shipperCode;
        this.shipperName = shipperName;
        this.deliveryAt = deliveryAt;
        this.exportStatus = exportStatus;
    }
}
