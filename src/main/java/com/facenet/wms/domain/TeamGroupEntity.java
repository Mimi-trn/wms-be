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
@Table(name = "team_group")
public class TeamGroupEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "team_group_id")
    private Integer teamGroupId;
    @Basic
    @Column(name = "team_group_code")
    private String teamGroupCode;
    @Basic
    @Column(name = "team_group_name")
    private String teamGroupName;
    @Basic
    @Column(name = "team_group_quota")
    private Integer teamGroupQuota;
    @Basic
    @Column(name = "team_group_note")
    private String teamGroupNote;
    @Basic
    @Column(name = "team_group_status")
    private Integer teamGroupStatus;
    @Basic
    @Column(name = "is_active")
    private Boolean isActive;
}
