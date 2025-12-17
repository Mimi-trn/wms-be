package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_location")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LocationEntity extends AbstractAuditingEntity<Integer> {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "location_id")
    private Integer id;

    @Basic
    @Column(name = "location_code")
    private String locationCode;

    @Basic
    @Column(name = "location_name")
    private String locationName;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Basic
    @Column(name = "is_locked")
    private Boolean isLocked = false;

    @Basic
    @Column(name = "has_child")
    private Boolean hasChild = false;

    @Basic
    @Column(name = "parent")
    private Integer parent;

    @Basic
    @Column(name = "description")
    private String description;

    @Basic
    @Column(name = "store_id")
    private Integer storeId;

    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;
}
