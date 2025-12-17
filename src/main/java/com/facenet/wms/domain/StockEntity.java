package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "wms_stock")
public class StockEntity extends AbstractAuditingEntity<Integer> {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;

    @Basic
    @Column(name = "product_code")
    private String productCode;

    @Basic
    @Column(name = "item_code")
    private String itemCode;

    @Basic
    @Column(name = "item_name")
    private String itemName;

    @Basic
    @Column(name = "item_group")
    private Integer itemGroup;

    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Basic
    @Column(name = "warehouse_name")
    private String warehouseName;

    @Basic
    @Column(name = "description")
    private String description;

    @Basic
    @Column(name = "uom")
    private String uom;

    @Basic
    @Column(name = "min_quantity")
    private Double minQuantity = 0D;

    @Basic
    @Column(name = "remain_quantity")
    private Double remainQuantity = 0D;

    @Basic
    @Column(name = "hold_quantity")
    private Double holdQuantity = 0D;

    @Basic
    @Column(name = "available_quantity")
    private Double availableQuantity;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "stock_quantity")
    private Double stockQuantity;

    @Column(name = "location_code")
    private String locationCode;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "totalStockQuantity")
    private Double totalStockQuantity;
}
