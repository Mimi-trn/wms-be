package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.CoittCitt1ViewEntity;
import com.facenet.wms.service.dto.CoittDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CoittCitt1ViewMapper {
    CoittDTO toDto(CoittCitt1ViewEntity entity);
}
