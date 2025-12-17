package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.FileDataEntity;
import com.facenet.wms.service.dto.FileDataDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface FileDataMapper extends EntityMapper<FileDataDTO, FileDataEntity>{
}
