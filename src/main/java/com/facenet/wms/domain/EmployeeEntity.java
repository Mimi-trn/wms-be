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
@Table(name = "employee")
public class EmployeeEntity extends AbstractAuditingEntity<Integer> {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "employee_id")
    private Integer id;
    @Basic
    @Column(name = "employee_code")
    private String employeeCode;
    @Basic
    @Column(name = "username")
    private String username;
    @Basic
    @Column(name = "employee_name")
    private String employeeName;
    @Basic
    @Column(name = "employee_phone")
    private String employeePhone;
    @Basic
    @Column(name = "employee_email")
    private String employeeEmail;
    @Basic
    @Column(name = "employee_note")
    private String employeeNote;
    @Basic
    @Column(name = "employee_status")
    private Integer employeeStatus;
    @Basic
    @Column(name = "team_group_id")
    private Integer teamGroupId;
    @Basic
    @Column(name = "employee_address")
    private String employeeAddress;
    @Basic
    @Column(name = "employee_position")
    private Integer employeePosition;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
}
