package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.PurchaseOrderEntity;
import com.facenet.wms.service.dto.PurchaseOrderDTO;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface PurchaseOrderMapper extends EntityMapper<PurchaseOrderDTO, PurchaseOrderEntity> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    PurchaseOrderEntity toEntity(PurchaseOrderDTO purchaseOrderDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateFromDTO(@MappingTarget PurchaseOrderEntity purchaseOrderEntity, PurchaseOrderDTO purchaseOrderDTO);

    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "InstantToLocalDate")
    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "InstantToLocalDate")
    PurchaseOrderDTO toDto(PurchaseOrderEntity purchaseOrderEntity);

    @Named("InstantToLocalDate")
    default LocalDate instantToLocalDate(Instant instant) {
        return LocalDate.ofInstant(instant, ZoneOffset.UTC);
    }

    @Named("LocalDateToInstant")
    default LocalDate LocalDateToInstant(Instant instant) {
        return LocalDate.ofInstant(instant, ZoneOffset.UTC);
    }
}
