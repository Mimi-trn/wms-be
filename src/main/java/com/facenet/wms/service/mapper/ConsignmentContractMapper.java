package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.ConsignmentContractEntity;
import com.facenet.wms.service.dto.ConsignmentContractDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ConsignmentContractMapper extends EntityMapper<ConsignmentContractDTO, ConsignmentContractEntity> {
    default void updateFromDTO(ConsignmentContractEntity consignmentContractEntity, ConsignmentContractDTO consignmentContractDTO) {
        if (consignmentContractDTO == null) {
            return;
        }
        consignmentContractEntity.setStatus(consignmentContractDTO.getStatus());
        consignmentContractEntity.setCustomerCode(consignmentContractDTO.getCustomerCode());
        consignmentContractEntity.setNote(consignmentContractDTO.getNote());
        //        consignmentContractEntity.setContractCreatedAt(consignmentContractDTO.getContractCreatedAt().atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
