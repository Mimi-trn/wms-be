package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "wms_notification_param")
public class NotificationParamEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "function_name")
    private String functionName;
    @Basic
    @Column(name = "group_receiver")
    private String groupReceiver;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
}
