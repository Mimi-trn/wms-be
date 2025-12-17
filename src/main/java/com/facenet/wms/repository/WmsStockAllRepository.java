package com.facenet.wms.repository;

import com.facenet.wms.domain.WmsStockAllEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WmsStockAllRepository extends JpaRepository<WmsStockAllEntity, String> {
}
