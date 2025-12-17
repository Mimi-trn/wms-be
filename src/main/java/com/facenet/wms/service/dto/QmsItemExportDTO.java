package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QmsItemExportDTO {
    private Integer id;
    private String exportRequestCode;//Mã yêu cầu xuất kho
    private String exportType; //Loại xuất kho, default: xuất kho sản xuất
    private String productCode; //Mã hàng hóa
    private String itemName; //Tên hàng hóa
    private String productName; //Cũng là tên hàng hóa
    private String uom; //Đơn vị tính
    private String description; //Mô tả
    private Double requestQuantity; //Số lượng yêu cầu
    private Double exportQuantity; //Số lượng thực xuất
    private String woCode; //Mã lệnh sản xuất
    private String note; //ghi chú
    private Instant exportRequestCreatedAt;
    private Instant gdnCreatedAt;
    private String gdnCreatedBy;
    private Instant deliveryAt;
    private String gdnCode;
}
