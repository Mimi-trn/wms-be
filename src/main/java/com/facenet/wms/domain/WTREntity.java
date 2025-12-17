package com.facenet.wms.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Data;

@Entity
@Table(name = "wms_wtr")
@Data
public class WTREntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "doc_num")
    private Integer docNum;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "wtr_code")
    private String wtrCode;

    @Column(name = "transfer_request_code")
    private String transferRequestCode;

    @Column(name = "from_whs_code")
    private String fromWhsCode;

    @Column(name = "bpl_name")
    private String bplName;

    @Column(name = "to_whs_code")
    private String toWhsCode;

    @Column(name = "doc_date")
    private Instant docDate;

    @Column(name = "sender")
    private String sender;

    @Column(name = "receiver")
    private String receiver;

    @Column(name = "note")
    private String note;

    @Column(name = "wtr_type")
    private Integer wtrType;

    @Column(name = "wtr_type_id")
    private String wtrTypeId; // Mô tả

    @Column(name = "doc_entry")
    private Integer docEntry;

    @Column(name = "line_num")
    private Integer lineNum;

    @Column(name = "status")
    private Integer status;

    @Column(name = "transfer_date")
    private Instant transferDate;

    @Column(name = "receive_date")
    private Instant receiveDate;

    @Column(name = "received_date")
    private Instant receivedDate;

    @Basic
    @Column(name = "post_date")
    private Instant postDate;

}
