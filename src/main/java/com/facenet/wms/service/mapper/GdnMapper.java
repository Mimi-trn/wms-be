package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.GdnEntity;
import com.facenet.wms.service.dto.GdnDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface GdnMapper extends EntityMapper<GdnDTO, GdnEntity> {

    @Mapping(target = "id", ignore = true)
    GdnEntity toEntity(GdnDTO gdnDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gdnCode", ignore = true)
    void updateFromDTO(@MappingTarget GdnEntity gdnEntity, GdnDTO gdnDTO);
}
