package com.facenet.wms.service.dto;

import com.facenet.wms.domain.AbstractAuditingEntity;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseOrderItemDTO extends AbstractAuditingEntity<Integer> {
    private Integer id;
    private String productCode;
    private String itemCode;
    private String poCode;
    private String itemName;
    private String description;
    private String itemType;
    private String supplier;
    private String supplierName;
    private String supplierUom;
    private String uom;
    private Double exchangeRate;
    private Double supplierQuantity;
    private Double openQuantity;
    private Double supplierUnitPrice;
    private Double discount;
    private Double amount;
    private String note;
    private Integer status = 1;
    private Double poQuantity;
    private Integer itemGroup;
    private Instant expiredDate;
    private Integer tax;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;

    public Boolean isValid() {
        return (
            !StringUtils.isEmpty(this.productCode) &&
                (
                    StringUtils.isEmpty(this.poCode) ||
                        (!StringUtils.isEmpty(this.poCode) && !StringUtils.isEmpty(this.supplier) && !StringUtils.isEmpty(this.supplierUom))
                ) &&
                !StringUtils.isEmpty(this.uom) &&
                this.exchangeRate != null &&
                this.supplierQuantity != null &&
                this.supplierUnitPrice != null &&
                this.exchangeRate >= 0 &&
                this.supplierQuantity >= 0 &&
                this.supplierUnitPrice >= 0 &&
                this.discount >= 0
        );
    }
}
