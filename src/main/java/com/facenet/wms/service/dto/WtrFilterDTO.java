package com.facenet.wms.service.dto;

import java.time.Instant;
import java.util.List;
import lombok.Data;

@Data
public class WtrFilterDTO {

    private Integer id;
    private Integer docNum;
    private Boolean isActive;
    private String createdBy;
    private List<Instant> createdAt;
    private String updatedBy;
    private List<Instant> updatedAt;
    private String wtrCode;
    private String transferRequestCode;
    private String fromWhsCode;
    private String fromWhsName;
    private String bplName;
    private String toWhsCode;
    private String toWhsName;
    private List<Instant> docDate;
    private String sender;
    private String receiver;
    private String note;
    private Integer wtrType;
    private String wtrTypeId; // Mô tả
    private Integer docEntry;
    private Integer lineNum;
    private Integer status;
}
