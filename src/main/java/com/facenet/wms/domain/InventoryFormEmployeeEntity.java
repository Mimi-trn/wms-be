package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "wms_link_inventory_form_employee")
@IdClass(InventoryFormEmployeeEntityPK.class)
public class InventoryFormEmployeeEntity {
    @Id
    @Column(name = "inventory_form_id")
    private Integer inventoryFormId;

    @Id
    @Column(name = "employee_id")
    private Integer employeeId;

}
