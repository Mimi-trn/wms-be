package com.facenet.wms.service.dto;

import com.facenet.wms.domain.EmailConfigurationEmployeeEntity;
import com.facenet.wms.domain.EmailConfigurationTeamGroupEntity;
import com.querydsl.core.annotations.QueryProjection;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class EmailConfigurationDTO {
    private Integer id;
    private String emailHeader;
    private Integer emailType;
    private String emailTypeString;
    private Integer status;
    private List<EmailConfigurationEmployeeEntity> employeeList = new ArrayList<>();
    private List<EmailConfigurationTeamGroupEntity> teamgroupList = new ArrayList<>();
    private String filterEmail;
    private String filterTeamGroup;
    private List<String> rl;
    private List<String> cl;
    private List<String> rgl;
    private List<String> cgl;
    private String receiverList = "";
    private String ccList = "";
    private String receiverGroupList = "";
    private String ccGroupList = "";



    @QueryProjection
    public EmailConfigurationDTO(Integer id, String emailHeader, Integer emailType, String emailTypeString, Integer status) {
        this.id = id;
        this.emailHeader = emailHeader;
        this.emailType = emailType;
        this.emailTypeString = emailTypeString;
        this.status = status;
    }
    @QueryProjection
    public EmailConfigurationDTO(Integer id, String emailHeader, Integer emailType, String emailTypeString, Integer status, String receiverList, String ccList, String receiverGroupList, String ccGroupList) {
        this.id = id;
        this.emailHeader = emailHeader;
        this.emailType = emailType;
        this.emailTypeString = emailTypeString;
        this.status = status;
        this.receiverList = receiverList;
        this.ccList = ccList;
        this.receiverGroupList = receiverGroupList;
        this.ccGroupList = ccGroupList;
    }
}
