package com.facenet.wms.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryFormEmployeeEntityPK implements Serializable {
    private Integer inventoryFormId;
    private Integer employeeId;
}
