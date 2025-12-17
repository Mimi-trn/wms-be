package com.facenet.wms.service.dto;

import java.time.Instant;
import java.util.List;
import lombok.Data;

@Data
public class TransferRequestFilterDTO {

    private Integer id;
    private Integer docNum;
    private Boolean isActive;
    private String createdBy;
    private List<Instant> createdAt;
    private String updatedBy;
    private List<Instant> updatedAt;
    private String wtrCode;
    private String transferRequestCode;
    private String fromWarehouseCode;
    private String bplName;
    private String toWarehouseCode;
    private List<Instant> docDate;
    private String sender;
    private String receiver;
    private String note;
    private Integer wtrType;
    private String wtrTypeId; // Mô tả
    private Integer docEntry;
    private Integer lineNum;
    private List<Instant> transferDate;
    private List<Instant> receivedDate;
}
