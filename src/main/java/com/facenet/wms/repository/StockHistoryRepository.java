package com.facenet.wms.repository;

import com.facenet.wms.domain.StockHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface StockHistoryRepository extends JpaRepository<StockHistoryEntity, Integer> {
    List<StockHistoryEntity> findByIsActiveTrue();
    List<StockHistoryEntity> findByStockDateAndIsActiveTrue(Instant stockDate);
}
