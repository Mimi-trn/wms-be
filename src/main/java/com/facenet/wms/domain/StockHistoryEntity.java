package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "wms_stock_history")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StockHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Basic
    @Column(name = "product_code")
    private String productCode;

    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Basic
    @Column(name = "remain_quantity")
    private Double remainQuantity;

    @Basic
    @Column(name = "stock_date")
    private Instant stockDate;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
}
