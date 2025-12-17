package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamGroupDTO {
    private Integer teamGroupId;
    private String teamGroupCode;
    private String teamGroupName;
    private Integer teamGroupQuota;
    private String teamGroupNote;
    private Integer teamGroupStatus;
}
