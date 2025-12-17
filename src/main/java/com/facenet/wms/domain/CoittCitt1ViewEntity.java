package com.facenet.wms.domain;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "coitt_citt1_view_v3")
@Getter
@Setter
public class CoittCitt1ViewEntity implements Serializable {

    @Id
    @Column(name = "products_id")
    private Integer id;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "pro_name")
    private String proName;

    @Column(name = "parent")
    private Integer parent;

    @Column(name = "tech_name")
    private String techName;

    @Column(name = "item_group_code")
    private Integer itemGroupCode;

    @Column(name = "unit")
    private String unit;

    @Column(name = "version")
    private String version;

    @Column(name = "note")
    private String note;

    @Column(name = "notice")
    private String notice;

    @Column(name = "is_template")
    private Boolean isTemplate;

    @Column(name = "status")
    private Integer status;

    @Column(name = "kind")
    private String kind;

    @Column(name = "bom_type")
    private String bomType;

    @Column(name = "production_description")
    private String productionDescription;

    @Column(name = "merchandise_group_code")
    private String merchandiseGroupCode;

    @Column(name = "quantity")
    private Double quantity;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_active")
    private Boolean isActive;
}
