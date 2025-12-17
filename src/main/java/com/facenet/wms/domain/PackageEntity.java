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
@Table(name = "wms_package")
public class PackageEntity extends AbstractAuditingEntity<Integer> {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;

    @Basic
    @Column(name = "item_id")
    private Integer itemId;

    @Basic
    @Column(name = "item_quantity")
    private Double itemQuantity; // slg hàng hóa trong 1 kiện

    @Basic
    @Column(name = "package_quantity")
    private Integer packageQuantity;

    @Basic
    @Column(name = "status")
    private Integer status = 1;

    @Basic
    @Column(name = "grn_code")
    private String grnCode;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Basic
    @Column(name = "import_package_quantity")
    private Integer importPackageQuantity; // slg kiện nhập

    @Column(name = "doc_entry")
    private Integer docEntry;

    @Column(name = "line_num")
    private Integer lineNum;

    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Basic
    @Column(name = "location_code")
    private String locationCode;

    @Basic
    @Column(name = "location_name")
    private String locationName;
}
