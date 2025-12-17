package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.VendorEntity;
import com.facenet.wms.service.dto.VendorDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface VendorMapper extends EntityMapper<VendorDTO, VendorEntity> {
}
