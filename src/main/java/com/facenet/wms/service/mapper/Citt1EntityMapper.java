package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.Citt1Entity;
import com.facenet.wms.service.dto.CoittDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface Citt1EntityMapper extends EntityMapper<CoittDTO, Citt1Entity> {
    @Mapping(target = "productCode", ignore = true)
    void updateFromDTO(@MappingTarget Citt1Entity citt1Entity, CoittDTO coittDTO);

    public default CoittDTO toDto(Citt1Entity entity) {
        if ( entity == null ) {
            return null;
        }

        CoittDTO coittDTO = new CoittDTO();

        coittDTO.setProductCode( entity.getMaterialCode() );
        coittDTO.setProName( entity.getProName() );
        coittDTO.setItemGroupCode( entity.getItemGroupCode() );
        coittDTO.setUnit( entity.getUnit() );
        coittDTO.setVersion( entity.getVersion() );
        coittDTO.setNote( entity.getNote() );
        coittDTO.setNotice( entity.getNotice() );
        coittDTO.setQuantity( entity.getQuantity() );
        coittDTO.setStatus( entity.getStatus() );
        coittDTO.setTechName( entity.getTechName() );
        coittDTO.setKind( entity.getKind() );

        return coittDTO;
    }
}
