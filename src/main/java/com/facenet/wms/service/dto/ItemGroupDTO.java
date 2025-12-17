package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ItemGroupDTO {

    private Integer id;
    private Integer itemGroupId;
    private String itemGroupName;
    private String itemCode;
    private String itemName;
    private String unit;
    private String description;
    private Boolean isActive;

    // getItemGroupList
    @QueryProjection
    public ItemGroupDTO(Integer id, Integer itemGroupId, String itemGroupName, String unit) {
        this.id = id;
        this.itemGroupId = itemGroupId;
        this.itemGroupName = itemGroupName;
        this.unit = unit;
    }

    @QueryProjection
    public ItemGroupDTO(String itemGroupName) {
        this.itemGroupName = itemGroupName;
    }

    // getItemList
    @QueryProjection
    public ItemGroupDTO(Integer id, String itemCode, String itemName, String unit) {
        this.id = id;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.unit = unit;
    }
}
