package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.EmployeeEntity;
import com.facenet.wms.service.dto.EmployeeDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface EmployeeMapper extends EntityMapper<EmployeeDTO, EmployeeEntity>{
}
