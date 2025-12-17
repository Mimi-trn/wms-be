package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.WoMaterialExportEntity;
import com.facenet.wms.service.dto.WoMaterialExportDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface WoMaterialExportMapper extends EntityMapper<WoMaterialExportDTO, WoMaterialExportEntity> {

    @Mapping(target = "woCode", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "productCode", ignore = true)
    void updateFromDTO(@MappingTarget WoMaterialExportEntity woMaterialExportEntity, WoMaterialExportDTO woMaterialExportDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unexportedQuantity", source = "quantity")
    WoMaterialExportEntity toEntity(WoMaterialExportDTO woMaterialExportDTO);
}
