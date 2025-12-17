package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.CoittEntity;
import com.facenet.wms.service.dto.CoittDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface CoittEntityMapper extends EntityMapper<CoittDTO, CoittEntity> {
    @Mapping(target = "productCode", ignore = true)
    void updateFromDTO(@MappingTarget CoittEntity coittEntity, CoittDTO coittDTO);
}
