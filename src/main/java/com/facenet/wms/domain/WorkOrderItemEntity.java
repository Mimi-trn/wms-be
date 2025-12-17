package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "wms_wo_item")
@Data
public class WorkOrderItemEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "wo_code")
    private String woCode;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "uom")
    private String uom;

    @Column(name = "request_quantity")
    private Double requestQuantity;


}
