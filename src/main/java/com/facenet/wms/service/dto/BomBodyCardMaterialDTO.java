package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BomBodyCardMaterialDTO {
    private Integer id;
    private String classify;
    private String materialCode;
    private String materialName;
    private String materialTechName;
    private Double quantity;
    private String quota;
    private String remarks;
    private String uom;
    private String version;
    private Integer bomBodyCardId;
    private String note;
    private String techFormCode;
    private Integer techFormId;
    private Boolean isHolded;

    @QueryProjection
    public BomBodyCardMaterialDTO(String classify, String materialCode, String materialName, String materialTechName, Double quantity, String quota, String remarks, String uom, String version, Integer bomBodyCardId, String techFormCode, Integer techFormId) {
        this.classify = classify;
        this.materialCode = materialCode;
        this.materialName = materialName;
        this.materialTechName = materialTechName;
        this.quantity = quantity;
        this.quota = quota;
        this.remarks = remarks;
        this.uom = uom;
        this.version = version;
        this.bomBodyCardId = bomBodyCardId;
        this.techFormCode = techFormCode;
        this.techFormId = techFormId;
    }
}
