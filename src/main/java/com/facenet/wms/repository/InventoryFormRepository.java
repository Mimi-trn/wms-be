package com.facenet.wms.repository;

import com.facenet.wms.domain.InventoryFormEntity;
import com.facenet.wms.service.dto.InventoryFormDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryFormRepository extends JpaRepository<InventoryFormEntity, Integer> {
    @Query(value = "SELECT COUNT(*) FROM wms_inventory_form c WHERE date(DATE_ADD(c.created_at, INTERVAL 7 HOUR)) = CURDATE()", nativeQuery = true)
    Integer countAllByCreatedAt();

    List<InventoryFormEntity> getAllByIsActiveTrueAndIsProcessedFalse();

    @Query(value = "select new com.facenet.wms.service.dto.InventoryFormDTO(if.id, if.inventoryFormCode, ir.id, ir.inventoryRequestCode,w.warehouseId, w.warehouseCode) from InventoryFormEntity if " +
        "join InventoryRequestEntity ir on if.inventoryRequestId = ir.id join WarehouseEntity w on w.warehouseId = ir.warehouseId order by if.createdAt limit 1")
    InventoryFormDTO getTheLatest();

    InventoryFormEntity findByInventoryRequestIdAndIsActiveIsTrue(Integer inventoryRequestId);

    @Query(value = "select count(g) from InventoryFormEntity g where g.isActive = true ")
    Integer countAudit();
}
