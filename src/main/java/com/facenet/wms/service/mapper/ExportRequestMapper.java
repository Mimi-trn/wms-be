package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ExportRequestEntity;
import com.facenet.wms.service.dto.ExportRequestDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ExportRequestMapper extends EntityMapper<ExportRequestDTO, ExportRequestEntity> {

    @Mapping(target = "exportRequestId", ignore = true)
    ExportRequestEntity toEntity(ExportRequestDTO exportRequestDTO);

    @Mapping(target = "exportRequestId", ignore = true)
    @Mapping(target = "exportRequestCode", ignore = true)
    @Mapping(target = "exportType", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateFromDTO(@MappingTarget ExportRequestEntity exportRequestEntity, ExportRequestDTO exportRequestDTO);
}
