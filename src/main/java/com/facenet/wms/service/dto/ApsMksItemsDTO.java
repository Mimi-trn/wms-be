package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApsMksItemsDTO {
    private Double importQuantity;
    private String productName;
    private String productCode;
    private String uom;
    private String woCode;

    @QueryProjection
    public ApsMksItemsDTO(
        String productCode,
        String productName,
        String uom,
        String woCode,
        Double importQuantity
    ) {
        this.productCode = productCode;
        this.productName = productName;
        this.uom = uom;
        this.importQuantity = importQuantity;
        this.woCode = woCode;
    }

    @QueryProjection
    public ApsMksItemsDTO(
        String productCode,
        Double importQuantity
    ) {
        this.productCode = productCode;
        if (importQuantity == null) {
            this.importQuantity = 0D;
        } else {
            this.importQuantity = importQuantity;
        }
    }
}
