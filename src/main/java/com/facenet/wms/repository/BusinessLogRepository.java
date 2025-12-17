package com.facenet.wms.repository;

import com.facenet.wms.domain.WmsBusinessLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessLogRepository extends JpaRepository<WmsBusinessLogEntity,Long> {
}
