package com.facenet.wms.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "wms_purchase_order_item")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseOrderItemEntity extends AbstractAuditingEntity<Integer> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "po_code")
    private String poCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "description")
    private String description;

    @Column(name = "item_type")
    private String itemType;

    @Column(name = "supplier")
    private String supplier;

    @Column(name = "supplier_name")
    private String supplierName;

    @Column(name = "supplier_uom")
    private String supplierUom;

    @Column(name = "uom")
    private String uom;

    @Column(name = "exchange_rate")
    private Double exchangeRate;

    @Column(name = "supplier_quantity")
    private Double supplierQuantity;

    @Column(name = "open_quantity")
    private Double openQuantity;

    @Column(name = "supplier_unit_price")
    private Double supplierUnitPrice;

    @Column(name = "discount")
    private Double discount;

    @Column(name = "amount")
    private Double amount;

    @Column(name = "note")
    private String note;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "po_quantity")
    private Double poQuantity;

    @Column(name = "item_group")
    private Integer itemGroup;

    @Column(name = "expired_date")
    private Instant expiredDate;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "tax")
    private Integer tax;

    @Column(name = "vendor_code")
    private String vendorCode;

    @Column(name = "vendor_name")
    private String vendorName;
}
