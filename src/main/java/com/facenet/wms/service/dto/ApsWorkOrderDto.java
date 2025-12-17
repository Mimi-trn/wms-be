package com.facenet.wms.service.dto;


import lombok.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.facenet.wms.service.utils.Message.PROFILE_NOT_NULL;
import static com.facenet.wms.service.utils.Message.TECH_FORM_NOT_NULL;

/**
 *
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApsWorkOrderDto extends BaseDynamicDTO implements Serializable {

//    @NotBlank(groups = InsertTechFormValidation.class)
//    @NotNull(groups = InsertTechFormValidation.class)
//    @NotEmpty(groups = InsertTechFormValidation.class)
@Valid
private List<ApsSellOrderProductDto> sellOrderProductList = new ArrayList<>();
    private List<ApsSellOrderWorkOrderDTO> sellOrderList = new ArrayList<>();
    private List<ApsWorkOrderStageDTO> stageList = new ArrayList<>();
    private List<ApsWorkOrderDto> apsWorkOrderList = new ArrayList<>();
    private List<Integer> statusList;
    private Long id;

    private String woCode;
    @NotNull(groups = InsertTechFormValidation.class, message = PROFILE_NOT_NULL)
    private Long profileId;
    //    @NotBlank(groups = InsertTechFormValidation.class, message = PRODUCT_CODE_NOT_NULL)
    private String productCode;
    private String productName;
    private Long orderQuantity;
    private Long totalQuantity;
    private Long completedQuantity;
    private Long passedQuantity;
    private Long notGoodQuantity;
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
    private Integer priority;
    private Long workOrderParentId;
    private String techFormId;
    private String approvedBy;
    private String checkedBy;
    @NotBlank(groups = InsertTechFormValidation.class, message = TECH_FORM_NOT_NULL)
    @NotNull(groups = InsertTechFormValidation.class, message = TECH_FORM_NOT_NULL)
    @NotEmpty(groups = InsertTechFormValidation.class, message = TECH_FORM_NOT_NULL)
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
    private String reason;
    private List<Integer> wmsStatusSearch;
    private Long quantityComplete;
    private Double rateFinish;
    private Double rateError;
    private Boolean wmsIsExportCompleted;
    public interface InsertTechFormValidation {
    }
}
