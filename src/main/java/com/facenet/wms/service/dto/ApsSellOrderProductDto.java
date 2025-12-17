package com.facenet.wms.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;


@Getter
@Setter
@ToString
@NoArgsConstructor
@Builder
public class ApsSellOrderProductDto extends BaseDynamicDTO implements Serializable {
    private Long id;
    private Long quantity;
    @NotBlank(groups = InsertProductionRequirement.class, message = "Mã yêu cầu sản xuất không được để trống")
    @NotNull(groups = InsertProductionRequirement.class, message = "Mã yêu cầu sản xuất không được để trống")
    @NotBlank(groups = InsertTechFormValidation.class, message = "Mã yêu cầu sản xuất không được để trống")
    @NotNull(groups = InsertTechFormValidation.class, message = "Mã yêu cầu sản xuất không được để trống")
    @NotEmpty(groups = {ApsWorkOrderDto.InsertTechFormValidation.class, InsertProductionRequirement.class}, message = "Mã yêu cầu sản xuất không được để trống")
    private String sellOrderProductCode;
    //    private String customerCode;
//    private String customerName;
//    private String addressSo;
    private Long totalQuantity;
    private Timestamp startTime;
    private Timestamp startTimeStart;
    private Timestamp startTimeEnd;
    private Timestamp endTime;
    private Timestamp endTimeStart;
    private Timestamp endTimeEnd;
    @NotBlank(groups = {ApsWorkOrderDto.InsertTechFormValidation.class, InsertTechFormValidation.class}, message = "Mã BOM không được để trống")
    @NotNull(groups = {ApsWorkOrderDto.InsertTechFormValidation.class, InsertTechFormValidation.class}, message = "Mã BOM không được để trống")
    @NotEmpty(groups = {ApsWorkOrderDto.InsertTechFormValidation.class, InsertTechFormValidation.class}, message = "Mã BOM không được để trống")
    private String bomCode;
    private Boolean isActive;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
//    @NotBlank(groups = {ApsWorkOrderDto.InsertTechFormValidation.class, InsertTechFormValidation.class}, message = "Mã sản phẩm không được để trông")
    private String productCode;
    private String productName;
    private String soCode;
    private Integer priority;
    private String note;
    private Integer status;
    //    private String sender;
//    private String taxCode;
    private String fileYcsxName;
    private List<ApsFileAndNameDto> fileLpNameList;
    private Integer fileYcsx;
    private String fileLp;
    private List<ApsStructureFileDesignDto> structureMaterials;
    private String noteDesign;
    private String imageProductionRequirementLink;
    private Map<String, ApsBomDetailDto> bomDetail;


    public ApsSellOrderProductDto(Long id, Long quantity, String sellOrderProductCode, Long totalQuantity, Timestamp startTime, Timestamp startTimeStart, Timestamp startTimeEnd, Timestamp endTime, Timestamp endTimeStart, Timestamp endTimeEnd, String bomCode, Boolean isActive, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy, String productCode, String productName, String soCode, Integer priority, String note, Integer status, String fileYcsxName, List<ApsFileAndNameDto> fileLpNameList, Integer fileYcsx, String fileLp, List<ApsStructureFileDesignDto> structureMaterials, String noteDesign, String imageProductionRequirementLink, Map<String, ApsBomDetailDto> bomDetail) {
        this.id = id;
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.startTimeStart = startTimeStart;
        this.startTimeEnd = startTimeEnd;
        this.endTime = endTime;
        this.endTimeStart = endTimeStart;
        this.endTimeEnd = endTimeEnd;
        this.bomCode = bomCode;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.priority = priority;
        this.note = note;
        this.status = status;
        this.fileYcsxName = fileYcsxName;
        this.fileLpNameList = fileLpNameList;
        this.fileYcsx = fileYcsx;
        this.fileLp = fileLp;
        this.structureMaterials = structureMaterials;
        this.noteDesign = noteDesign;
        this.imageProductionRequirementLink = imageProductionRequirementLink;
        this.bomDetail = bomDetail;
    }

    public ApsSellOrderProductDto(Long id, Long quantity, String sellOrderProductCode, Long totalQuantity, Timestamp startTime, Timestamp startTimeStart, Timestamp startTimeEnd, Timestamp endTime, Timestamp endTimeStart, Timestamp endTimeEnd, String bomCode, Boolean isActive, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy, String productCode, String productName, String soCode, Integer priority, String note, String noteDesign, Integer status, String fileYcsxName, List<ApsFileAndNameDto> fileLpNameList, Integer fileYcsx, String fileLp, String imageProductionRequirementLink, Map<String, ApsBomDetailDto> bomDetail) {
        this.id = id;
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.startTimeStart = startTimeStart;
        this.startTimeEnd = startTimeEnd;
        this.endTime = endTime;
        this.endTimeStart = endTimeStart;
        this.endTimeEnd = endTimeEnd;
        this.bomCode = bomCode;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.priority = priority;
        this.note = note;
        this.noteDesign = noteDesign;
        this.status = status;
        this.fileYcsxName = fileYcsxName;
        this.fileLpNameList = fileLpNameList;
        this.fileYcsx = fileYcsx;
        this.fileLp = fileLp;
        this.imageProductionRequirementLink = imageProductionRequirementLink;
        this.bomDetail = bomDetail;
    }

    public ApsSellOrderProductDto(Long id, Long quantity, String sellOrderProductCode, Long totalQuantity, Timestamp startTime, Timestamp startTimeStart, Timestamp startTimeEnd, Timestamp endTime, Timestamp endTimeStart, Timestamp endTimeEnd, String bomCode, Boolean isActive, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy, String productCode, String productName, String soCode, Integer priority, String note, Integer status, String fileYcsxName, List<ApsFileAndNameDto> fileLpNameList, Integer fileYcsx, String fileLp, String imageProductionRequirementLink, Map<String, ApsBomDetailDto> bomDetail) {
        this.id = id;
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.startTimeStart = startTimeStart;
        this.startTimeEnd = startTimeEnd;
        this.endTime = endTime;
        this.endTimeStart = endTimeStart;
        this.endTimeEnd = endTimeEnd;
        this.bomCode = bomCode;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.priority = priority;
        this.note = note;
        this.status = status;
        this.fileYcsxName = fileYcsxName;
        this.fileLpNameList = fileLpNameList;
        this.fileYcsx = fileYcsx;
        this.fileLp = fileLp;
        this.imageProductionRequirementLink = imageProductionRequirementLink;
        this.bomDetail = bomDetail;
    }

    public ApsSellOrderProductDto(Long id, Long quantity, String sellOrderProductCode, Long totalQuantity, Timestamp startTime, Timestamp startTimeStart, Timestamp startTimeEnd, Timestamp endTime, Timestamp endTimeStart, Timestamp endTimeEnd, String bomCode, Boolean isActive, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy, String productCode, String productName, String soCode, Integer priority, String note, Integer status, String fileYcsxName, List<ApsFileAndNameDto> fileLpNameList, Integer fileYcsx, String fileLp, Map<String, ApsBomDetailDto> bomDetail) {
        this.id = id;
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.startTimeStart = startTimeStart;
        this.startTimeEnd = startTimeEnd;
        this.endTime = endTime;
        this.endTimeStart = endTimeStart;
        this.endTimeEnd = endTimeEnd;
        this.bomCode = bomCode;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.priority = priority;
        this.note = note;
        this.status = status;
        this.fileYcsxName = fileYcsxName;
        this.fileLpNameList = fileLpNameList;
        this.fileYcsx = fileYcsx;
        this.fileLp = fileLp;
        this.bomDetail = bomDetail;
    }


    public ApsSellOrderProductDto(Long quantity, String sellOrderProductCode, Long totalQuantity, Timestamp startTime, Timestamp startTimeStart, Timestamp startTimeEnd, Timestamp endTime, Timestamp endTimeStart, Timestamp endTimeEnd, String bomCode, Boolean isActive, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy, String productCode, String productName, String soCode, Integer priority, String note, Integer status, String fileYcsxName, List<ApsFileAndNameDto> fileLpNameList, Integer fileYcsx, String fileLp) {
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.startTimeStart = startTimeStart;
        this.startTimeEnd = startTimeEnd;
        this.endTime = endTime;
        this.endTimeStart = endTimeStart;
        this.endTimeEnd = endTimeEnd;
        this.bomCode = bomCode;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.priority = priority;
        this.note = note;
        this.status = status;
        this.fileYcsxName = fileYcsxName;
        this.fileLpNameList = fileLpNameList;
        this.fileYcsx = fileYcsx;
        this.fileLp = fileLp;
    }

    public ApsSellOrderProductDto(Long id, Long quantity, String sellOrderProductCode, Long totalQuantity, Timestamp startTime, Timestamp startTimeStart, Timestamp startTimeEnd, Timestamp endTime, Timestamp endTimeStart, Timestamp endTimeEnd, String bomCode, Boolean isActive, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy, String productCode, String productName, String soCode, Integer priority, String note, Integer status, String fileYcsxName, List<ApsFileAndNameDto> fileLpNameList, Integer fileYcsx, String fileLp) {
        this.id = id;
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.startTimeStart = startTimeStart;
        this.startTimeEnd = startTimeEnd;
        this.endTime = endTime;
        this.endTimeStart = endTimeStart;
        this.endTimeEnd = endTimeEnd;
        this.bomCode = bomCode;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.priority = priority;
        this.note = note;
        this.status = status;
        this.fileYcsxName = fileYcsxName;
        this.fileLpNameList = fileLpNameList;
        this.fileYcsx = fileYcsx;
        this.fileLp = fileLp;
    }

    public ApsSellOrderProductDto(Long id, String sellOrderProductCode, String soCode, String productCode, String productName, Long quantity, Long totalQuantity, String bomCode, String note, Integer status, Timestamp startTime, Timestamp endTime) {
        this.id = id;
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.endTime = endTime;
        this.bomCode = bomCode;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.status = status;
        this.note = note;
    }

    public ApsSellOrderProductDto(Long id, Long quantity, Long totalQuantity, Timestamp startTime, Timestamp endTime, String bomCode, String productCode, String productName, String soCode, String note) {
        this.id = id;
        this.quantity = quantity;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.endTime = endTime;
        this.bomCode = bomCode;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.note = note;
    }

    public ApsSellOrderProductDto(Long id, String soCode, String productCode, String productName, Long quantity, Long totalQuantity, String bomCode, String note, Timestamp startTime, Timestamp endTime, Integer status) {
        this.id = id;
        this.soCode = soCode;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.totalQuantity = totalQuantity;
        this.bomCode = bomCode;
        this.note = note;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }


    public ApsSellOrderProductDto(Long id, String sellOrderProductCode, String soCode, String productCode, String productName, Long quantity, Long totalQuantity, String bomCode, String note, Integer status, Timestamp startTime, Timestamp endTime, Instant createdAt) {
        this.id = id;
        this.sellOrderProductCode = sellOrderProductCode;
        this.soCode = soCode;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.totalQuantity = totalQuantity;
        this.bomCode = bomCode;
        this.note = note;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdAt = createdAt;
    }

    public ApsSellOrderProductDto(Long id, String soCode, String productCode, String productName, Long quantity, String bomCode, String note, Timestamp startTime, Timestamp endTime) {
        this.id = id;
        this.soCode = soCode;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.bomCode = bomCode;
        this.note = note;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public ApsSellOrderProductDto(String soCode, String productCode, String productName, Long quantity, String bomCode, Integer status) {
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.bomCode = bomCode;
        this.quantity = quantity;
        this.status = status;
    }

    public ApsSellOrderProductDto(Long id, Long quantity, String sellOrderProductCode, Long totalQuantity, Timestamp startTime, Timestamp endTime, String bomCode, Boolean isActive, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy, String productCode, String productName, String soCode, Integer priority, String note, Integer status, String fileYcsxName, List<ApsFileAndNameDto> fileLpNameList, Integer fileYcsx, String fileLp) {
        this.id = id;
        this.quantity = quantity;
        this.sellOrderProductCode = sellOrderProductCode;
        this.totalQuantity = totalQuantity;
        this.startTime = startTime;
        this.endTime = endTime;
        this.bomCode = bomCode;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.productCode = productCode;
        this.productName = productName;
        this.soCode = soCode;
        this.priority = priority;
        this.note = note;
        this.status = status;
//        this.sender = sender;
        this.fileYcsxName = fileYcsxName;
        this.fileLpNameList = fileLpNameList;
        this.fileYcsx = fileYcsx;
        this.fileLp = fileLp;
    }


    public interface InsertTechFormValidation {
    }

    public interface InsertProductionRequirement {
    }
}
