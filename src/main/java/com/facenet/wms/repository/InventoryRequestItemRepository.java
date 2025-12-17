package com.facenet.wms.repository;

import com.facenet.wms.domain.InventoryRequestItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryRequestItemRepository extends JpaRepository<InventoryRequestItemEntity, Integer> {
}
