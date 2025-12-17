package com.facenet.wms.service.dto;

import com.facenet.wms.domain.ImportRequestEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QmsMksImportRequestDTO extends WmsImportRequestDTO {
    private String customerCode;
    private String importRequestCode;
    private String consignmentContractCode;
    private Integer importType;
    private String invoiceCode;
    private String iqcRequestCode;
    private Boolean isActive;
    private String note;
    private Integer numberOfWarehouse;
    private String poCode;
    private String returnReceiptCode;
    private String shipper;
    private String soCode;
    private Integer status;
    private String warehouseCode;
    private String woCode;
    private Integer iqcStatus;
    private String iqcUserId;
    private String productCode;
    private String productName;

    List<QmsMksItemsDTO> itemsDTOList;

    public QmsMksImportRequestDTO(ImportRequestEntity importRequestEntity) {
        this.customerCode = importRequestEntity.getCustomerCode();
        this.importRequestCode = importRequestEntity.getImportRequestCode();
        this.consignmentContractCode = importRequestEntity.getConsignmentContractCode();
        this.importType = importRequestEntity.getImportType();
        this.invoiceCode = importRequestEntity.getImportRequestCode();
        this.isActive = true;
        this.note = importRequestEntity.getNote();
        this.numberOfWarehouse = importRequestEntity.getNumberOfWarehouse();
        this.poCode = importRequestEntity.getPoCode();
        this.returnReceiptCode = importRequestEntity.getReturnReceiptCode();
        this.shipper = importRequestEntity.getShipper();
        this.soCode = importRequestEntity.getSoCode();
        this.status = importRequestEntity.getStatus();
        this.warehouseCode = importRequestEntity.getWarehouseCode();
        this.woCode = importRequestEntity.getWoCode();
        this.iqcStatus = 1;
        this.iqcUserId = importRequestEntity.getIqcRequestCode();
    }
}
