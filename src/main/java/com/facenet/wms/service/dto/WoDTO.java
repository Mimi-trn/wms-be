package com.facenet.wms.service.dto;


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
public class WoDTO {
    private List<WoDTO> apsWorkOrderList = new ArrayList<>();
    private List<Integer> statusList;
    private Long id;
    private String woCode;
    private String productCode;
    private String productName;
    private Long orderQuantity;
    private Long totalQuantity;
    private Long completedQuantity;
    private Long passedQuantity;
    private Long notGoodQuantity;
    private Long compensationQuantity;
    private Float completedRate;
    private Float errorRate;
    private Timestamp createDate;
    private Timestamp createDateFrom;
    private Timestamp createDateTo;
    private Timestamp startDate;
    private Timestamp startDateFrom;
    private Timestamp startDateTo;
    private Timestamp endDate;
    private Timestamp endDateFrom;
    private Timestamp endDateTo;
    private Timestamp realEndDate;
    private Timestamp realEndDateFrom;
    private Timestamp realEndDateTo;
    private Integer status;
    private Long workOrderParentId;
    private String techFormId;
    private String createdBy;
    private String approvedBy;
    private String checkedBy;
    private Integer lotNumber;
    private Integer totalLotNumber;
    private Instant updatedAt;
    private String updatedBy;
}
