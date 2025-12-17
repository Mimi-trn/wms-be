package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Entity
@Data
@Table(name = "wms_owtr")
public class WmsOwtr {

    @EmbeddedId
    private WmsOwtrId wmsOwtrId;

    @Column(name = "doc_num")
    private Integer docNum;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "transfer_code")
    private String transferCode;

    @Column(name = "transfer_request_code" )
    private String transferRequestCode;

    @Column(name = "from_whs_code")
    private String fromWhsCode;

    @Column(name = "bpl_name")
    private String bplName;

    @Column(name = "to_whs_code")
    private String toWhsCode;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "quantity")
    private Double quantity;

    @Column(name = "open_quantity")
    private Double openQuantity;

    @Column(name = "doc_date")
    private Instant docDate;

    @Column(name = "uom")
    private String uom;


    @Column(name = "sender")
    private String sender;

    @Column(name = "note")
    private String note;

    @Column(name = "wtr_type")
    private Integer wtrType;

    @Column(name = "wtr_type_id")
    private String wtrTypeId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Embeddable
    public static class WmsOwtrId implements Serializable {
        @Column(name = "doc_entry")
        private Integer docEntry;

        @Column(name = "line_num")
        private Integer lineNum;
    }

}
