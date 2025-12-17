package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "link_vendor_coitt")
@IdClass(VendorCoittEntityPK.class)
public class VendorCoittEntity {
    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    @Column(name = "vendor_code")
    private String vendorCode;

    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    @Column(name = "item_code")
    private String itemCode;
}
