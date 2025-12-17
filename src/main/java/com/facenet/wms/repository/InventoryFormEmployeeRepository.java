package com.facenet.wms.repository;

import com.facenet.wms.domain.InventoryFormEmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryFormEmployeeRepository extends JpaRepository<InventoryFormEmployeeEntity, String> {

    @Query( value = "select i.employeeId from InventoryFormEmployeeEntity i where i.inventoryFormId = ?1")
    List<Integer> getByInventoryFormId(Integer inventoryFormId);
    InventoryFormEmployeeEntity findByInventoryFormIdAndEmployeeId(Integer inventoryFormId, Integer employeeId);
}
