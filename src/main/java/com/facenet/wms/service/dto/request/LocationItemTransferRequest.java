package com.facenet.wms.service.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationItemTransferRequest {

    private Integer transferItemId;

    private String wtrCode; // Mã phiếu chuyển kho

    private String fromWarehouseCode;

    private String fromLocationCode;

    private Double itemQuantity; // Số lượng hàng mỗi kiện

    private Integer packageQuantity; // Số lượng kiện tại vị trí

    private String toWarehouseCode; // Mã kho đích

    private String toLocationCode;

    private String wtrTypeId; // Mô tả
}
