package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_link_location_warehouse")
@IdClass(LocationWarehouseEntityPK.class)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LocationWarehouseEntity {
    @Id
    @Column(name = "location_id")
    Integer locationId;

    @Id
    @Column(name = "warehouse_code")
    String warehouseCode;
}
