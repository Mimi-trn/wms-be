package com.facenet.wms.service.dto;

import lombok.*;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ApsTechFormDto extends BaseDynamicDTO implements Serializable {
    private Long id;
    private List<ApsSellOrderProductDto> sellOrderProductList = new ArrayList<>();
    private List<ApsWorkOrderDto> apsWorkOrderList = new ArrayList<>();
    private String woCode;
    private Long profileId;
    private Long orderQuantity;
    private Long totalQuantity;
    private Timestamp createDate;
    private Timestamp startDate;
    private Timestamp endDate;
    private Integer status;
    private Integer priority;
    private Long workOrderParentId;
    private String approvedBy;
    private String checkedBy;
    private String lotId;
    private Integer lotNumber;
    private Integer totalLotNumber;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
    private String note;
    private Long imageProductionRequirementStructureLink;
    private Integer type;
    private String packaging;
    private String erpSignature;
    private String qaSignature;
    private String directorSignature;
    private String erpSignatureTime;
    private String qaSignatureTime;
    private String directorSignatureTime;
}
