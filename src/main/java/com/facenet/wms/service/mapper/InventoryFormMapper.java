package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.InventoryFormEntity;
import com.facenet.wms.service.dto.InventoryFormDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface InventoryFormMapper extends EntityMapper<InventoryFormDTO, InventoryFormEntity> {
    default public InventoryFormEntity toEntity(InventoryFormDTO dto) {
        if ( dto == null ) {
            return null;
        }

        InventoryFormEntity inventoryFormEntity = new InventoryFormEntity();

        if (dto.getId() != null){
            inventoryFormEntity.setId( dto.getId() );
        }
        inventoryFormEntity.setInventoryFormCode( dto.getInventoryFormCode() );
        inventoryFormEntity.setRefusalReason( dto.getRefusalReason() );
        inventoryFormEntity.setIsProcessed( dto.getIsProcessed() );
        inventoryFormEntity.setConclusion( dto.getConclusion() );
        inventoryFormEntity.setStatus( dto.getStatus() );

        return inventoryFormEntity;
    }
    @Mapping(target = "id", ignore = true)
    void updateFromDTO(@MappingTarget InventoryFormEntity inventoryFormEntity, InventoryFormDTO inventoryFormDTO);
}
