package com.facenet.wms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "wms_view_gdn_all")
@Data
public class WmsGdnAllEntity {

    private String exportRequestCode;
    @Id
    private String gdnCode;
    private Integer exportType;
    private String woCode;
    private String lotId;
    private String lotNumber;
    private Instant createdAt;
    private Instant updatedAt;
    private Integer status;
    private Integer export_status;
}
