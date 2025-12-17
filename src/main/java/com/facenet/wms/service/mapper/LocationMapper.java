package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.service.dto.LocationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface LocationMapper extends EntityMapper<LocationDTO, LocationEntity>{
    @Mapping(target = "id", ignore = true)
    void updateFromDTO(@MappingTarget LocationEntity locationEntity, LocationDTO locationDTO);
}
