package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.WoProductExportEntity;
import com.facenet.wms.service.dto.WoProductExportDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface WoProductExportMapper extends EntityMapper<WoProductExportDTO, WoProductExportEntity> {

    @Mapping(target = "woCode", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productCode", ignore = true)
    void updateFromDTO(@MappingTarget WoProductExportEntity woProductExportEntity, WoProductExportDTO woProductExportDTO);

    @Mapping(target = "id", ignore = true)
    WoProductExportEntity toEntity(WoProductExportDTO woProductExportDTO);
}
