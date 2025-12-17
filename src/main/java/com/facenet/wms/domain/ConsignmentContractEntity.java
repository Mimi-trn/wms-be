package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "wms_consignment_contract")
public class ConsignmentContractEntity extends AbstractAuditingEntity<Integer> {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "consignment_contract_id")
    private Integer id;

    @Basic
    @Column(name = "consignment_contract_code")
    private String consignmentContractCode;

    @Basic
    @Column(name = "customer_code")
    private String customerCode;

    @Basic
    @Column(name = "status")
    private Integer status;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Basic
    @Column(name = "contract_created_at")
    private Instant contractCreatedAt;

    @Basic
    @Column(name = "note")
    private String note;

    @Basic
    @Column(name = "iqc_created")
    private Boolean iqcCreated = false;

    @Basic
    @Column(name = "delivery_at")
    private Instant deliveryAt;
}
