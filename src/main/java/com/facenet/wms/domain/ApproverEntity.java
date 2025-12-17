package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "employee")
public class ApproverEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "employee_id")
    private Integer employeeId;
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
    private Boolean employeeStatus;
    @Basic
    @Column(name = "team_group_id")
    private Integer teamGroupId;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive;
}
