package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "item_group")
public class ItemGroupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "item_group_id")
    private Integer itemGroupId;

    @Column(name = "item_group_name")
    private String itemGroupName;

    @Column(name = "unit")
    private String unit;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "description")
    private String description;
}
