package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ItemExportEntity;
import com.facenet.wms.service.dto.ItemExportDTO;
import com.facenet.wms.service.dto.QmsItemExportDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ItemExportMapper extends EntityMapper<ItemExportDTO, ItemExportEntity> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "stockId", ignore = true)
    void updateFromDTO(@MappingTarget ItemExportEntity itemExportEntity, ItemExportDTO itemExportDTO);

    @Mapping(target = "id", ignore = true)
    ItemExportEntity toEntity(ItemExportDTO itemExportDTO);

    @Mapping(target = "productName", source = "itemName")
    QmsItemExportDTO toDtoQms(ItemExportEntity itemExportEntity);
}
