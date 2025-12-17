package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.PurchaseOrderItemEntity;
import com.facenet.wms.service.dto.PurchaseOrderItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface PurchaseOrderItemMapper extends EntityMapper<PurchaseOrderItemDTO, PurchaseOrderItemEntity> {
    @Mapping(target = "poCode", ignore = true)
    void updateFromDTO(@MappingTarget PurchaseOrderItemEntity entity, PurchaseOrderItemDTO dto);

    @Mapping(target = "id", ignore = true)
    PurchaseOrderItemEntity toEntity(PurchaseOrderItemDTO dto);

}
