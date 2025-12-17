package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsignmentContractDTO {

    private String consignmentContractCode;
    private String customerCode;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String address;
    private Integer status;
    private String note;
    private Instant contractCreatedAt;
    private Instant contractCreatedAt2;
    private Instant createdAt;
    private Instant createdAt2;
    private String createdBy;
    private Instant updatedAt;
    private Instant updatedAt2;
    private String updatedBy;
    private Boolean iqcCreated;
    private Instant deliveryAt;
    private Instant deliveryAt2;
    private List<ItemDTO> itemList;
    @QueryProjection
    public ConsignmentContractDTO(
        String consignmentContractCode,
        String customerCode,
        String customerName,
        String customerPhone,
        String customerEmail,
        String address,
        Integer status,
        String note,
        Instant contractCreatedAt,
        Instant deliveryAt,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        Boolean iqcCreated
    ) {
        this.consignmentContractCode = consignmentContractCode;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerEmail = customerEmail;
        this.address = address;
        this.status = status;
        this.note = note;
        this.contractCreatedAt = contractCreatedAt;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.deliveryAt = deliveryAt;
        this.iqcCreated = iqcCreated;
    }
}
