package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.WarningEntity;
import com.facenet.wms.service.dto.WarningDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface WarningMapper extends EntityMapper<WarningDTO, WarningEntity> {
}
