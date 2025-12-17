package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ItemTransferEntity;
import com.facenet.wms.service.dto.ItemTransferDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ItemTransferMapper extends EntityMapper<ItemTransferDTO, ItemTransferEntity> {}
