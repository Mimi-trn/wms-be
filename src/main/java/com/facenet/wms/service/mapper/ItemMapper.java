package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.QmsMksItemsDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ItemMapper extends EntityMapper<ItemDTO, ItemEntity> {
    @Mapping(target = "importRequestCode", ignore = true)
    void updateFromDTO(@MappingTarget ItemEntity itemEntity, ItemDTO itemDTO);

    @Mapping(target = "id", ignore = true)
    ItemEntity toEntity(ItemDTO itemDTO);


    @Mapping(target = "id", ignore = true)
    ItemEntity toEntityQms(QmsMksItemsDTO mksItemsDTO);
}
