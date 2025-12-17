package com.facenet.wms.enums;

public enum WorkOrderStatus {
    WAIT_MATERIALS(6),
    WAIT_PRODUCING(7),
    PRODUCING(8),
    WAIT_IMPORT(9),
    COMPLETED(10),
    DELIVERY(11),
    STOP_PRODUCING(12)
    ;

    private final Integer value;

    WorkOrderStatus(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
