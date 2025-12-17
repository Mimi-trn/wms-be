package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "wms_purchase_order")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderEntity extends AbstractAuditingEntity<Integer>{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "po_id")
    private Integer id;

    @Column(name = "po_code")
    private String poCode;

    @Column(name = "source")
    private Integer source;

    @Column(name = "status")
    private Integer status;

    @Column(name = "tracking_status")
    private Integer trackingStatus = 1;

    @Column(name = "currency")
    private Integer currency;

    @Column(name = "exchange_rate")
    private Double exchangeRate;

    @Column(name = "deliveryAt")
    private LocalDate deliveryAt;

    @Column(name = "note")
    private String note;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "pr_code")
    private String prCode;

    @Column(name = "document_at")
    private LocalDate documentAt;

    @Column(name = "discount")
    private Double discount;

    @Column(name = "tax")
    private Double tax;

    @Column(name = "shipping_type")
    private Integer shippingType;

    @Column(name = "ship_to")
    private String shipTo;

    @Column(name = "supplier_address")
    private String supplierAddress;

    @Column(name = "iqc_created")
    private Boolean iqcCreated = false;

    @Column(name = "vendor_code")
    private String vendorCode;

    @Column(name = "vendor_name")
    private String vendorName;

    @Override
    public Integer getId() {
        return this.id;
    }
}
