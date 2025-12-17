package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "citt1")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Citt1Entity extends AbstractAuditingEntity<Integer> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CITT1_id")
    private Integer id;

    @Basic
    @Column(name = "material_code")
    private String materialCode;

    @Basic
    @Column(name = "products_code")
    private String productCode;

    @Basic
    @Column(name = "pro_name")
    private String proName;

    @Basic
    @Column(name = "tech_name")
    private String techName;

    @Basic
    @Column(name = "item_group_code")
    private Integer itemGroupCode;

    @Basic
    @Column(name = "production_norm")
    private Double productionNorm;

    @Basic
    @Column(name = "unit")
    private String unit;

    @Basic
    @Column(name = "kind")
    private String kind;

    @Basic
    @Column(name = "version")
    private String version;

    @Basic
    @Column(name = "note")
    private String note;

    @Basic
    @Column(name = "notice")
    private String notice;

    @Basic
    @Column(name = "is_template")
    private Boolean isTemplate;

    @Basic
    @Column(name = "quantity")
    private Double quantity;

    @Basic
    @Column(name = "ware_house")
    private String wareHouse;

    @Basic
    @Column(name = "status")
    private Integer status;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "material_replace_code")
    private String materialReplaceCode;
    //    @ManyToOne
    //    @JoinColumn(name = "merchandise_group_id")
    //    private MerchandiseGroupEntity merchandiseGroupEntity;
    //
    //    @ManyToOne
    //    @JoinColumn(name = "coitt_id")
    //    private CoittEntity coittEntity;
}
