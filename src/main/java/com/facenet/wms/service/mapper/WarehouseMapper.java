package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.WarehouseEntity;
import com.facenet.wms.service.dto.WarehouseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface WarehouseMapper extends EntityMapper<WarehouseDTO, WarehouseEntity>{
}
