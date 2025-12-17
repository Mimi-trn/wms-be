package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.LocationPackageEntity;
import com.facenet.wms.service.dto.LocationPackageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface LocationPackageMapper extends EntityMapper<LocationPackageDTO, LocationPackageEntity> {

    @Mapping(target = "id", ignore = true)
    LocationPackageEntity toEntity(LocationPackageDTO locationPackageDTO);
}
