package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.InventoryRequestItemEntity;
import com.facenet.wms.service.dto.InventoryRequestItemDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryRequestItemMapper {

    InventoryRequestItemEntity toEntity(InventoryRequestItemDTO dto);
    InventoryRequestItemDTO toDTO(InventoryRequestItemEntity entity);

}
