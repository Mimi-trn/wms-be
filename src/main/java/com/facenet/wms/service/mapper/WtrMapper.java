package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.WTREntity;
import com.facenet.wms.service.dto.WtrDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface WtrMapper extends EntityMapper<WtrDTO, WTREntity> {
    @Mapping(target = "id", ignore = true)
    abstract WTREntity toEntity(WtrDTO wtrDTO);
}
