package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.StockHistoryEntity;
import com.facenet.wms.service.dto.StockDTO;
import org.mapstruct.*;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface StockHistoryMapper extends EntityMapper<StockDTO, StockHistoryEntity> {
    @Mapping(target = "id", ignore = true)
    StockHistoryEntity toEntity(StockDTO dto);


}
