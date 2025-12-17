package com.facenet.wms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_warehouses")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseEntity extends AbstractAuditingEntity<Integer> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "warehouse_id")
    private Integer warehouseId;

    @Size(max = 50)
    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Column(name = "warehouse_name")
    private String warehouseName;

    @Column(name = "description")
    private String description;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "is_active")
    private Boolean isActive = true;

    public WarehouseEntity(String warehouseCode, String warehouseName, String description) {
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.description = description;
    }

    @Override
    public Integer getId() {
        return this.warehouseId;
    }

    @Override
    public String toString() {
        return "WarehouseEntity{" +
            "warehouseId=" + warehouseId +
            ", warehouseCode='" + warehouseCode + '\'' +
            ", warehouseName='" + warehouseName + '\'' +
            ", description='" + description + '\'' +
            ", status=" + status +
            ", isActive=" + isActive +
            '}';
    }
}
