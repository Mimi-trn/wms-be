package com.facenet.wms.repository;

import com.facenet.wms.domain.WarehouseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<WarehouseEntity, Integer> {
    List<WarehouseEntity> findByWarehouseCode(String code);

    @Query(value = "SELECT EXISTS (SELECT * FROM wms_warehouses w WHERE w.warehouse_name =?1 AND w.status = 1)", nativeQuery = true)
    Integer existsByWarehouseNameAndStatus(String name);

    Boolean existsByWarehouseCode(String code);

    WarehouseEntity findTopByOrderByWarehouseIdDesc();

    @Query(value = "SELECT * FROM wms_warehouses w WHERE w.is_active = true", nativeQuery = true)
    Page<WarehouseEntity> getAll(Pageable pageable);

    List<WarehouseEntity> findAllByStatusIsNotLike(Integer status);

    List<WarehouseEntity> findByWarehouseCodeAndIsActiveTrue(String warehouseCode);

    WarehouseEntity findByIdAndIsActiveTrue(Integer id);

    WarehouseEntity findByWarehouseNameAndIsActiveTrue(String name);
}
