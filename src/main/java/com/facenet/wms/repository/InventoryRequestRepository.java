package com.facenet.wms.repository;

import com.facenet.wms.domain.InventoryRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryRequestRepository extends JpaRepository<InventoryRequestEntity, Integer> {
    @Query(value = "SELECT COUNT(*) FROM wms_inventory_request c WHERE date(DATE_ADD(c.created_at, INTERVAL 7 HOUR)) = CURDATE()", nativeQuery = true)
    Integer countAllByCreatedAt();
}
