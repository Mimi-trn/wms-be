package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "wms_link_export_item_location_package", schema = "master_data_management_mkv", catalog = "")
public class ExportItemLocationPackageEntity extends AbstractAuditingEntity<Integer>{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "export_item_id")
    private Integer exportItemId;
    @Basic
    @Column(name = "gdn_code")
    private String gdnCode;
    @Basic
    @Column(name = "location_package_id")
    private Integer locationPackageId;
    @Basic
    @Column(name = "export_package_quantity")
    private Integer exportPackageQuantity;
    @Basic
    @Column(name = "pickup_quantity")
    private Integer pickupQuantity = 0;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    public ExportItemLocationPackageEntity(
        Integer exportItemId,
        String gdnCode,
        Integer locationPackageId,
        Integer exportPackageQuantity
    ) {
        this.exportItemId = exportItemId;
        this.gdnCode = gdnCode;
        this.locationPackageId = locationPackageId;
        this.exportPackageQuantity = exportPackageQuantity;
    }
}
