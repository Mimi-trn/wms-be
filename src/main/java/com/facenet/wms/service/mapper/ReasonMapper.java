package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ReasonEntity;
import com.facenet.wms.service.dto.ReasonDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ReasonMapper extends EntityMapper<ReasonDTO, ReasonEntity> {

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    ReasonEntity toEntity(ReasonDTO reasonDTO);

    @Mapping(target = "grnCode", ignore = true)
    @Mapping(target = "importRequestCode", ignore = true)
    void updateFromDTO(@MappingTarget ReasonEntity reasonEntity, ReasonDTO reasonDTO);
}
