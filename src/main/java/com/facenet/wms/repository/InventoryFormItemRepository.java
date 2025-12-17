package com.facenet.wms.repository;

import com.facenet.wms.domain.InventoryFormItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryFormItemRepository extends JpaRepository<InventoryFormItemEntity, Integer> {

}
