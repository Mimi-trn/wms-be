package com.facenet.wms.service.dto;

import com.facenet.wms.domain.ImportRequestEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IqcRequestDTO {

    private String importRequestCode;
    private Integer importType;
    private String poCode;
    private String warehouseCode;
    private String warehouseName;
    private String consignmentContractCode;
    private String soCode;
    private Integer status;
    private Timestamp createdAt;
    private String createdBy;
    private Timestamp updatedAt;
    private String updatedBy;
    private String customerCode;
    private String invoiceCode;
    private String note;
    private Integer iqcStatus;
    private String iqcUserId;
    private String contractCode;
    private Timestamp deliveryAt;
    private Boolean isActive;
    private Instant requestExpirationDate;
    private List<ItemIqcDTO> itemIqcDTOList;

    public IqcRequestDTO (ImportRequestEntity importRequestEntity, List<ItemDTO> itemDTOList) {
        this.importRequestCode = importRequestEntity.getImportRequestCode();
        this.importType = importRequestEntity.getImportType();
        this.poCode = importRequestEntity.getPoCode();
        this.warehouseCode = importRequestEntity.getWarehouseCode();
        this.consignmentContractCode = importRequestEntity.getConsignmentContractCode();
        this.status = importRequestEntity.getStatus();
        this.customerCode = importRequestEntity.getCustomerCode();
        this.note = importRequestEntity.getNote();
        this.requestExpirationDate = importRequestEntity.getRequestExpirationDate();
        if (importRequestEntity.getDeliveryAt() != null) {
            this.deliveryAt = Timestamp.from(importRequestEntity.getDeliveryAt());
        }
        List<ItemIqcDTO> itemIqcDTOList = new ArrayList<>();
        for (ItemDTO itemDTO : itemDTOList) {
            itemIqcDTOList.add(new ItemIqcDTO(itemDTO));
        }
        this.itemIqcDTOList = itemIqcDTOList;
        this.isActive = true;
    }
}
