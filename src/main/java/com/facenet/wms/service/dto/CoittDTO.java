package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CoittDTO extends BaseDynamicDTO implements Serializable {

    private Integer id;
    private String productCode;
    private String proName;
    private String proParent;
    private String techName;
    private Integer itemGroupCode;
    private String unit;
    private String version;
    private String note;
    private String notice;
    private Boolean isTemplate;
    private Double quantity;
    private Integer parent;
    private Integer status;
    private String kind;

    private String bomType;
    private String proDesc;
    private String merchandiseGroup;

    private String oldVersion;

    private Double remainQuantity;

    @JsonIgnore
    private Instant createdAt;

    public CoittDTO(String productCode, String proName, String techName, String unit, String version, String note) {
        this.productCode = productCode;
        this.proName = proName;
        this.techName = techName;
        this.unit = unit;
        this.version = version;
        this.note = note;
    }
}
