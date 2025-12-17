package com.facenet.wms.domain;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "wms_opdn_oign")
@Data
public class WmsOpdnOign {

    @EmbeddedId
    private WmsOpdnOignId wmsOpdnOignId;

    @Column(name = "id")
    private Integer id;

    @Column(name = "actual_quantity")
    private Double actualQuantity;

    @Column (name = "product_code")
    private String productCode;

    @Column(name = "uom")
    private String uom;

    @Column(name = "doc_num")
    private Integer docNum;

    @Column(name = "grn_code")
    private String grnCode;

    @Column(name = "import_request_code")
    private String importRequestCode;

    @Column(name = "is_active")
    private Boolean is_active;

    @Column(name = "wo_code")
    private String woCode;

    @Column(name = "whs_code")
    private String whsCode;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "vendor_code")
    private String vendorCode;

    @Column(name = "vendor_name")
    private String vendorName;

    @Column(name = "comments")
    private String comments;

    @Column(name = "import_request_type")
    private Integer importRequestType;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "bpl_name")
    private String bplName;

    @Column(name = "quantity")
    private Double quantity;

    @Column(name = "open_quantity")
    private Double openQuantity;

    @Column(name = "status")
    private Integer status;

    @Column(name = "import_status")
    private Integer importStatus;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "package_quantity")
    private Integer packageQuantity;

    @Column(name = "package_status")
    private Integer packageStatus;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Embeddable
    public static class WmsOpdnOignId implements Serializable {
        @Column(name = "doc_entry")
        private Integer docEntry;

        @Column(name = "line_num")
        private Integer lineNum;
    }


}
