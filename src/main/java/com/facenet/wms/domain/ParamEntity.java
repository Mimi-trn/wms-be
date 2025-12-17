package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "param")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ParamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "param_id")
    private Integer paramId;

    @Basic
    @Column(name = "param_code")
    private String paramCode;

    @Basic
    @Column(name = "param_value")
    private String paramValue;

    @Basic
    @Column(name = "param_desc")
    private String paramDesc;

    @Basic
    @Column(name = "exchange_rate")
    private Double exchangeRate;
}
