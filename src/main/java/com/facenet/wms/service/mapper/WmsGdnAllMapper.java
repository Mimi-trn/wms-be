package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.WmsGdnAllEntity;
import com.facenet.wms.service.dto.WmsGdnAllDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WmsGdnAllMapper {
    WmsGdnAllDTO toDto(WmsGdnAllEntity entity);
}
