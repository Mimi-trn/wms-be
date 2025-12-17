package com.facenet.wms.repository;

import com.facenet.wms.domain.StockReportEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockReportEntityRepository extends JpaRepository<StockReportEntity, Integer> {
    @Query(
        """
        SELECT s.itemCode, s.itemName, s.itemGroupName,
        SUM(CASE WHEN s.docDate < :start THEN COALESCE(s.inQuantity, 0) ELSE 0 END)-
        SUM(CASE WHEN s.docDate < :start THEN COALESCE(s.outQuantity, 0) ELSE 0 END),
        SUM(CASE WHEN s.docDate >= :start AND s.docDate <= :end THEN COALESCE(s.inQuantity, 0) ELSE 0 END),
        SUM(CASE WHEN s.docDate >= :start AND s.docDate <= :end THEN COALESCE(s.outQuantity, 0) ELSE 0 END),
        SUM(CASE WHEN s.docDate <= :end THEN COALESCE(s.inQuantity, 0) ELSE 0 END) -
        SUM(CASE WHEN s.docDate <= :end THEN COALESCE(s.outQuantity, 0) ELSE 0 END)
        FROM StockReportEntity s
        WHERE (:isEmpty = true OR s.itemGroupId IN :itemGroupIds)
          AND (:warehouseCode IS NULL OR s.warehouseCode = :warehouseCode)
        GROUP BY s.itemCode, s.itemName, s.itemGroupName
    """
    )
    List<Object[]> getStockSummary(
        @Param("start") Instant start,
        @Param("end") Instant end,
        @Param("itemGroupIds") List<Integer> itemGroupIds,
        @Param("isEmpty") boolean isEmpty,
        @Param("warehouseCode") String warehouseCode
    );
}
