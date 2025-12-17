package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.PackageEntity;
import com.facenet.wms.service.dto.PackageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface PackageMapper extends EntityMapper<PackageDTO, PackageEntity> {

    @Mapping(target = "id", ignore = true)
    PackageEntity toEntity(PackageDTO packageDTO);
}
