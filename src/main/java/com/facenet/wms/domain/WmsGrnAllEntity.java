package com.facenet.wms.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

@Data
@Entity
@Table(name = "wms_grn_all")
public class WmsGrnAllEntity {
    @Id
    private String grnCode;
    private String importRequestCode;
    private Integer importType;
    private String warehouseCode;
    private String woCode;
    private Integer status;
    private Instant createdAt;
    private Instant updatedAt;
    private Integer importStatus;
}
