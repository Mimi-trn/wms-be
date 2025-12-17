package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ProductionRequirementItemsEntity;
import com.facenet.wms.service.dto.BomBodyCardMaterialDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ProductionRequirementItemMapper extends EntityMapper<BomBodyCardMaterialDTO, ProductionRequirementItemsEntity> {

}
