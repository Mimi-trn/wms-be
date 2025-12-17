package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ApproverEntity;
import com.facenet.wms.service.dto.ApproverDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ApproverMapper extends EntityMapper<ApproverDTO, ApproverEntity> {
}
