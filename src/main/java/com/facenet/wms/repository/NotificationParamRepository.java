package com.facenet.wms.repository;

import com.facenet.wms.domain.NotificationParamEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationParamRepository extends JpaRepository<NotificationParamEntity, Integer> {
    NotificationParamEntity findNotificationParamEntityByFunctionNameAndIsActiveTrue(String functionName);
}
