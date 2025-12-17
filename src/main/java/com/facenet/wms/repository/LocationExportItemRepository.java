package com.facenet.wms.repository;

import com.facenet.wms.domain.LocationExportItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationExportItemRepository extends JpaRepository<LocationExportItemEntity, Integer> {
}
