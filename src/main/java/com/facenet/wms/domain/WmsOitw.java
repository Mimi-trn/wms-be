package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "wms_oitw")
@Data
public class WmsOitw {

    @Data
    @Embeddable
    public static class WmsOitwId implements Serializable{
        @Column(name = "whs_code")
        private String whsCode;

        @Column(name = "item_code")
        private String itemCode;
    }

    @EmbeddedId
    private WmsOitwId wmsOitwId;

    @Column(name = "uid")
    private String uid;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "description")
    private String description;

    @Column(name = "whs_name")
    private String whsName;

    @Column(name = "uom")
    private String uom;

    @Column(name = "min_quantity")
    private Double minQuantity;

    @Column(name = "whs_id")
    private Integer whsId;

    @Column(name = "item_group")
    private Integer itemGroup;

    @Column(name = "total_quantity")
    private Double totalQuantity;

    @Column(name = "hold_quantity")
    private Double holdQuantity;

    @Column(name = "available_quantity")
    private Double availableQuantity;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

}
