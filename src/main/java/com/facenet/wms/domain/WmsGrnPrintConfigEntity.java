package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "wms_grn_print_config", schema = "master_data_management_test", catalog = "")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WmsGrnPrintConfigEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private int id;
    @Basic
    @Column(name = "company_name")
    private String companyName;
    @Basic
    @Column(name = "company_address")
    private String companyAddress;
    @Basic
    @Column(name = "company_logo")
    private String companyLogo;
    @Basic
    @Column(name = "is_active")
    private Integer isActive;}
