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
@Table(name = "wms_link_email_configuration_employee")
public class EmailConfigurationEmployeeEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "email_id")
    private Integer emailId;
    @Basic
    @Column(name = "employee_id")
    private Integer employeeId;
    @Basic
    @Column(name = "type")
    private Integer type;
    @Basic
    @Column(name = "employee_name")
    private String employeeName;
    @Basic
    @Column(name = "email")
    private String email;

    public EmailConfigurationEmployeeEntity(Integer emailId, Integer employeeId, Integer type, String employeeName, String email) {
        this.emailId = emailId;
        this.employeeId = employeeId;
        this.type = type;
        this.employeeName = employeeName;
        this.email = email;
    }
}
