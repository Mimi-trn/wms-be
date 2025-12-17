package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ParamEntity;
import com.facenet.wms.service.dto.ParamDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ParamMapper extends EntityMapper<ParamDTO, ParamEntity> {

    @Mapping(target = "paramId", ignore = true)
    ParamEntity toEntity(ParamDTO paramDTO);
}
