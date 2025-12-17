package com.facenet.wms.service.dto;

import com.querydsl.core.annotations.QueryProjection;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StockLocationDTO {

    private Integer id;
    private String warehouseCode;
    private String itemCode;
    private String itemName;
    private String itemGroup;
    private String warehouseName;
    private Double totalStockQuantity;
    private String uom;
    private String productCode;
    private Double remainQuantity;
    private String description;
    private List<ListLocationDTO> locations;
    private List<GrnLocationDTO> grnLocationList;
    private List<GdnLocationDTO> gdnLocationList;

    // getAllV2
    // getAllByWarehouseCode
    @QueryProjection
    public StockLocationDTO(
        Integer id,
        String warehouseCode,
        String warehouseName,
        String itemCode,
        String itemName,
        String itemGroup,
        Double totalStockQuantity,
        String uom,
        String productCode,
        Double remainQuantity,
        String description
    ) {
        this.id = id;
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.itemCode = itemCode;
        this.totalStockQuantity = totalStockQuantity;
        this.uom = uom;
        this.itemName = itemName;
        this.itemGroup = itemGroup;
        this.productCode = productCode;
        this.remainQuantity = remainQuantity;
        this.description = description;
    }
}
