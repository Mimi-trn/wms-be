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
@Table(name = "wms_link_email_configuration_team_group")
public class EmailConfigurationTeamGroupEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;
    @Basic
    @Column(name = "email_id")
    private Integer emailId;
    @Basic
    @Column(name = "team_group_id")
    private Integer teamGroupId;
    @Basic
    @Column(name = "type")
    private Integer type;
    @Basic
    @Column(name = "team_group_name")
    private String teamGroupName;

    public EmailConfigurationTeamGroupEntity(Integer emailId, Integer teamGroupId, Integer type, String teamGroupName) {
        this.emailId = emailId;
        this.teamGroupId = teamGroupId;
        this.type = type;
        this.teamGroupName = teamGroupName;
    }
}
