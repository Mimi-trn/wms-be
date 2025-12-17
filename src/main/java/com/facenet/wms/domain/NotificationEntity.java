package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "wms_notification")
public class NotificationEntity extends AbstractAuditingEntity<Integer>{
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "heading")
    private String heading;
    @Basic
    @Column(name = "message")
    private String message;
    @Basic
    @Column(name = "is_read")
    private Boolean isRead;
    @Basic
    @Column(name = "receiver")
    private String receiver;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive;
}
