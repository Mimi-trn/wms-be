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
@Table(name = "wms_email_configuration")
public class EmailConfigurationEntity extends AbstractAuditingEntity<Integer> {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "email_id")
    private Integer id;
    @Basic
    @Column(name = "email_header")
    private String emailHeader;
    @Basic
    @Column(name = "email_type")
    private Integer emailType;
    @Basic
    @Column(name = "email_type_string")
    private String emailTypeString;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Basic
    @Column(name = "receiver_list")
    private String receiverList;
    @Basic
    @Column(name = "cc_list")
    private String ccList;
    @Basic
    @Column(name = "receiver_group_list")
    private String receiverGroupList;
    @Basic
    @Column(name = "cc_group_list")
    private String ccGroupList;


    public EmailConfigurationEntity(String emailHeader, Integer emailType, String emailTypeString, Integer status) {
        this.emailHeader = emailHeader;
        this.emailType = emailType;
        this.emailTypeString = emailTypeString;
        this.status = status;
    }
}
