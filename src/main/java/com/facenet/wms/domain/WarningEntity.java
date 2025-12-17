package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_warning")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WarningEntity extends AbstractAuditingEntity<Integer> {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "warning_id")
    private Integer id;
    @Basic
    @Column(name = "warning_code")
    private String warningCode;
    @Basic
    @Column(name = "content")
    private String content;
    @Basic
    @Column(name = "warning_type")
    private Integer warningType;
    @Basic
    @Column(name = "status")
    private Integer status;
    @Basic
    @Column(name = "is_read")
    private Boolean isRead = false;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
}
