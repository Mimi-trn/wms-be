package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class WmsItemExportSAPDTO {
    private String exportRequestCode;
    private String itemName;
    private String uom;
    private Integer itemGroup;
    private String commments;
    private Double requestQuantity;

    @QueryProjection
    public WmsItemExportSAPDTO(String exportRequestCode, String itemName, String uom, Integer itemGroup, String commments, Double requestQuantity) {
        this.exportRequestCode = exportRequestCode;
        this.itemName = itemName;
        this.uom = uom;
        this.itemGroup = itemGroup;
        this.commments = commments;
        this.requestQuantity = requestQuantity;
    }
}
