package com.facenet.wms.service.dto;

import java.time.Instant;

public class BillQuantityDTO {
    private Instant startAt;
    private Instant endAt;
    private Integer grnPoQuantity;
    private Integer grnTpQuantity;
    private Integer grnOtherQuantity;
    private Integer gdnNvlQuantity;
    private Integer gdnOtherQuantity;
    private Integer auditQuantity;

    public Instant getStartAt() {
        return startAt;
    }

    public void setStartAt(Instant startAt) {
        this.startAt = startAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public void setEndAt(Instant endAt) {
        this.endAt = endAt;
    }

    public void setGrnTpQuantity(Integer grnTpQuantity) {
        this.grnTpQuantity = grnTpQuantity;
    }

    public Integer getGrnPoQuantity() {
        return grnPoQuantity;
    }

    public void setGrnPoQuantity(Integer grnPoQuantity) {
        this.grnPoQuantity = grnPoQuantity;
    }

    public Integer getGrnTpQuantity() {
        return grnTpQuantity;
    }

    public void setGrnTpPoQuantity(Integer grnTpQuantity) {
        this.grnTpQuantity = grnTpQuantity;
    }

    public Integer getGrnOtherQuantity() {
        return grnOtherQuantity;
    }

    public void setGrnOtherQuantity(Integer grnOtherQuantity) {
        this.grnOtherQuantity = grnOtherQuantity;
    }

    public Integer getGdnNvlQuantity() {
        return gdnNvlQuantity;
    }

    public void setGdnNvlQuantity(Integer gdnNvlQuantity) {
        this.gdnNvlQuantity = gdnNvlQuantity;
    }

    public Integer getGdnOtherQuantity() {
        return gdnOtherQuantity;
    }

    public void setGdnOtherQuantity(Integer gdnOtherQuantity) {
        this.gdnOtherQuantity = gdnOtherQuantity;
    }

    public Integer getAuditQuantity() {
        return auditQuantity;
    }

    public void setAuditQuantity(Integer auditQuantity) {
        this.auditQuantity = auditQuantity;
    }
}
