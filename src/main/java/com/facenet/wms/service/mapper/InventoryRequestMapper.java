package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.InventoryRequestEntity;
import com.facenet.wms.service.dto.InventoryRequestDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface InventoryRequestMapper extends EntityMapper<InventoryRequestDTO, InventoryRequestEntity> {
    default public InventoryRequestEntity toEntity(InventoryRequestDTO dto) {
        if ( dto == null ) {
            return null;
        }

        InventoryRequestEntity inventoryRequestEntity = new InventoryRequestEntity();
        if (dto.getId() != null){
            inventoryRequestEntity.setId( dto.getId() );
        }
        inventoryRequestEntity.setInventoryRequestCode( dto.getInventoryRequestCode() );
        inventoryRequestEntity.setWarehouseId( dto.getWarehouseId() );
        inventoryRequestEntity.setInventoryType( dto.getInventoryType() );
        inventoryRequestEntity.setRequesterId( dto.getRequesterId() );
        inventoryRequestEntity.setRequestAt( dto.getRequestAt() );
        inventoryRequestEntity.setRefusalReason( dto.getRefusalReason() );
        inventoryRequestEntity.setRecallReason( dto.getRecallReason() );
        inventoryRequestEntity.setContent( dto.getContent() );
        inventoryRequestEntity.setStatus( dto.getStatus() );

        return inventoryRequestEntity;
    }
    @Mapping(target = "id", ignore = true)
    void updateFromDTO(@MappingTarget InventoryRequestEntity inventoryRequestEntity, InventoryRequestDTO inventoryRequestDTO);
}
