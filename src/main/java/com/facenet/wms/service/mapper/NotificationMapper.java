package com.facenet.wms.service.mapper;

import com.facenet.wms.domain.NotificationEntity;
import com.facenet.wms.service.DateTimeService;
import com.facenet.wms.service.dto.NotificationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface NotificationMapper extends EntityMapper<NotificationDTO, NotificationEntity>{
    DateTimeService datetime = new DateTimeService();

    NotificationDTO toDto(NotificationEntity notificationEntity);

    NotificationEntity toEntity(NotificationDTO notificationDTO);

}
