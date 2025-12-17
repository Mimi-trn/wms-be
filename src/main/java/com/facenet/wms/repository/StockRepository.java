package com.facenet.wms.repository;

import com.facenet.wms.domain.StockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface StockRepository extends JpaRepository<StockEntity, Integer> {
    StockEntity findByProductCodeAndIsActiveTrue(String productCode);
    StockEntity findByProductCodeAndWarehouseCodeAndIsActiveTrue(String productCode, String warehouseCode);
    List<StockEntity> findAllByWarehouseCodeIgnoreCaseAndIsActiveTrueOrderByRemainQuantityDesc(String warehouseCode);
    StockEntity findByIdAndIsActiveTrue(Integer id);
    @Query(value = "select s from StockEntity s where s.remainQuantity < s.minQuantity and s.isActive = true ")
    List<StockEntity> findAllByRemainQuantityLessThanMinQuantity();
    @Query(value = "select s from StockEntity s where s.remainQuantity < ?1 and s.isActive = true ")
    List<StockEntity> findAllByRemainQuantityLessThan(Double warningQuantity);

}
