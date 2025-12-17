package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "wms_vendor_param")
public class VendorParamEntity extends AbstractAuditingEntity<Integer>{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "product_code")
    private String productCode;
    @Basic
    @Column(name = "vendor_code")
    private String vendorCode;
    @Basic
    @Column(name = "param_value")
    private String paramValue;
    @Basic
    @Column(name = "exchange_rate")
    private Double exchangeRate;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VendorParamEntity that = (VendorParamEntity) o;
        return id == that.id && Objects.equals(productCode, that.productCode) && Objects.equals(vendorCode, that.vendorCode) && Objects.equals(paramValue, that.paramValue) && Objects.equals(exchangeRate, that.exchangeRate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productCode, vendorCode, paramValue, exchangeRate);
    }
}
