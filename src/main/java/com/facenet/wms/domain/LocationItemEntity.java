package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_link_location_item")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LocationItemEntity extends AbstractAuditingEntity<Integer>
{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "location_code")
    private String locationCode;

    @Column(name = "item_code")
    private String itemCode;
}
