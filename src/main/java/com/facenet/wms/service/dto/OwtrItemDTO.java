package com.facenet.wms.service.dto;

import com.facenet.wms.domain.WmsOwtr;
import com.querydsl.core.annotations.QueryProjection;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OwtrItemDTO {

    private WmsOwtr.WmsOwtrId id;
    private String itemCode;
    private String name;
    private String fromWhsCode;
    private String toWhsCode;
    private String uom;
    private Double quantity;

    // danh sách item
    @QueryProjection
    public OwtrItemDTO(WmsOwtr.WmsOwtrId id, String itemCode, String name, String uom, Double quantity) {
        this.id = id;
        this.itemCode = itemCode;
        this.name = name;
        this.uom = uom;
        this.quantity = quantity;
    }
}
