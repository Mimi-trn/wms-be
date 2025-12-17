package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ExportItemLocationPackageEntity;
import com.facenet.wms.service.dto.ExportItemLocationPackageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ExportItemLocationPackageMapper extends EntityMapper<ExportItemLocationPackageDTO, ExportItemLocationPackageEntity> {
    @Mapping(target = "id", ignore = true)
    ExportItemLocationPackageEntity toEntity(ExportItemLocationPackageDTO exportItemLocationPackageDTO);
}
