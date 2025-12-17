package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ImportRequestEntity;
import com.facenet.wms.service.dto.QmsMksImportRequestDTO;
import com.facenet.wms.service.dto.WmsImportRequestDTO;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ImportRequestEntityMapper extends EntityMapper<WmsImportRequestDTO, ImportRequestEntity> {
    @Mapping(target = "importRequestCode", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    ImportRequestEntity toEntity(WmsImportRequestDTO wmsImportRequestDTO);

    @Mapping(target = "importRequestCode", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateFromDTO(@MappingTarget ImportRequestEntity importRequestEntity, WmsImportRequestDTO wmsImportRequestDTO);

    @Mapping(target = "importRequestCode", ignore = true)
    @Mapping(target = "id", ignore = true)
    ImportRequestEntity toEntityQms (QmsMksImportRequestDTO qmsMksImportRequestDTO);
}
