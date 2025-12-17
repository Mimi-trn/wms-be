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
@Table(name = "mrp_product_orders")
public class ProductOrdersEntity extends AbstractAuditingEntity<Integer> {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "product_order_id")
    private Integer id;
    @Basic
    @Column(name = "mrp_po_id")
    private String mrpPoId;
    @Basic
    @Column(name = "product_order_code")
    private String productOrderCode;
    @Basic
    @Column(name = "customer_code")
    private String customerCode;
    @Basic
    @Column(name = "customer_name")
    private String customerName;
    @Basic
    @Column(name = "product_order_type")
    private String productOrderType;
    @Basic
    @Column(name = "order_date")
    private Instant orderDate;
    @Basic
    @Column(name = "deliver_date")
    private Instant deliveryAt;
    @Basic
    @Column(name = "sale_id")
    private String saleId;
    @Basic
    @Column(name = "sale_name")
    private String saleName;
    @Basic
    @Column(name = "priority")
    private Integer priority;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "wh_status")
    private Integer whStatus = 1;
    @Basic
    @Column(name = "note")
    private String note;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Basic
    @Column(name = "external_po")
    private String externalPo;
    @Basic
    @Column(name = "state")
    private String state;
    @Basic
    @Column(name = "type")
    private String type;
    @Basic
    @Column(name = "warehouse_list")
    private String warehouseList;
    @Basic
    @Column(name = "forecast_name")
    private String forecastName;
    @Basic
    @Column(name = "forecast_source")
    private String forecastSource;
    @Basic
    @Column(name = "forecast_mode")
    private String forecastMode;
    @Basic
    @Column(name = "forecast_land_mark")
    private String forecastLandMark;
}
