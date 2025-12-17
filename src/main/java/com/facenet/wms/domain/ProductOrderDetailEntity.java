package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mrp_product_order_detail")
public class ProductOrderDetailEntity extends AbstractAuditingEntity<Integer> {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "product_order_detail_id")
    private Integer id;
    @Basic
    @Column(name = "product_code")
    private String productCode;
    @Basic
    @Column(name = "product_order_code")
    private String productOrderCode;
    @Basic
    @Column(name = "product_name")
    private String productName;
    @Basic
    @Column(name = "description")
    private String description;
    @Basic
    @Column(name = "unit")
    private String uom;
    @Basic
    @Column(name = "quantity")
    private Double quantity;
    @Basic
    @Column(name = "hold_quantity")
    private Double holdQuantity;
    @Basic
    @Column(name = "order_date")
    private Instant orderDate;
    @Basic
    @Column(name = "deliver_date")
    private Instant deliveryAt;
    @Basic
    @Column(name = "supply_type")
    private String supplyType;
    @Basic
    @Column(name = "priority")
    private Integer priority;
    @Basic
    @Column(name = "bom_version")
    private String bomVersion;
    @Basic
    @Column(name = "bom_status")
    private Integer bomStatus;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "note")
    private String note;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Basic
    @Column(name = "item_index")
    private Integer itemIndex;
    @Basic
    @Column(name = "material_children_count")
    private Integer materialChildrenCount;
    @Basic
    @Column(name = "is_holded")
    private Boolean isHolded;
}
