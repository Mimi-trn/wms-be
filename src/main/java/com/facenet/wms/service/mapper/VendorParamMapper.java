package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.VendorParamEntity;
import com.facenet.wms.service.dto.VendorParamDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface VendorParamMapper extends EntityMapper<VendorParamDTO, VendorParamEntity>{
    @Mapping(target = "vendorCode", ignore = true)
    @Mapping(target = "productCode", ignore = true)
    void updateFromDTO(@MappingTarget VendorParamEntity vendorParam, VendorParamDTO vendorParamDTO);
}
