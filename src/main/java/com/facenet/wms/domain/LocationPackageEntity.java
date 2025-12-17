package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_link_location_package")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LocationPackageEntity {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "location_id")
    private Integer locationId;
    @Basic
    @Column(name = "package_id")
    private Integer packageId;
    @Basic
    @Column(name = "package_quantity")
    private Integer packageQuantity;
    @Basic
    @Column(name = "package_hold_quantity")
    private Integer packageHoldQuantity = 0;
    @Basic
    @Column(name = "putaway_quantity")
    private Integer putawayQuantity;
    @Basic
    @Column(name = "import_package_quantity")
    private Integer importPackageQuantity;
    @Basic
    @Column(name = "doc_entry")
    private Integer docEntry;
    @Basic
    @Column(name = "line_num")
    private Integer lineNum;/**/

}
