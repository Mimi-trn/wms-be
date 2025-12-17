package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.GrnEntity;
import com.facenet.wms.service.dto.GrnDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface GrnEntityMapper extends EntityMapper<GrnDTO, GrnEntity> {

    @Mapping(target = "grnCode", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    GrnEntity toEntity(GrnDTO grnDTO);

    GrnDTO toDto(GrnEntity grnEntity);

    @Mapping(target = "grnCode", ignore = true)
    @Mapping(target = "importType", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateFromDTO(@MappingTarget GrnEntity grnEntity, GrnDTO grnDTO);
}
