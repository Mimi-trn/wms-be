package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.TeamGroupEntity;
import com.facenet.wms.service.dto.TeamGroupDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface TeamGroupMapper extends EntityMapper<TeamGroupDTO, TeamGroupEntity> {
}
