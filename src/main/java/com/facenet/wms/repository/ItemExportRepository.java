package com.facenet.wms.repository;

import com.facenet.wms.domain.ItemExportEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;

public interface ItemExportRepository extends JpaRepository<ItemExportEntity, Integer> {

    @Query("""
       SELECT i.itemCode, SUM(i.actualQuantity)
       FROM ItemExportEntity i
       WHERE i.exportDate BETWEEN :start AND :end
       GROUP BY i.itemCode
       """)
    List<Object[]> totalExport(@Param("start") Instant start, @Param("end") Instant end);

    @Query("""
       SELECT i.itemCode, SUM(i.actualQuantity)
       FROM ItemExportEntity i
       GROUP BY i.itemCode
       """)
    List<Object[]> totalExportAll();

    List<ItemExportEntity> findAllByItemCodeAndWoCodeAndGdnCodeNull(String itemCode, String woCode);

    List<ItemExportEntity> findAllByGdnCode(String gdnCode);

    ItemExportEntity findByIdAndIsActiveTrue(Integer id);

    List<ItemExportEntity> findAllByExportRequestCodeAndIsActiveTrue(String exportRequestCode);

    ItemExportEntity findAllByExportRequestCodeAndGdnCodeNullAndItemCodeAndIsActiveTrue(String exportRequestCode, String itemCode);

    List<ItemExportEntity> findAllByExportRequestCodeAndGdnCodeNullAndIsActiveTrue(String exportRequestCode);

    @Query(
        value = "select ie " +
        "from ItemExportEntity ie " +
        "where ie.isActive = true " +
        "and exists (select 1 from ExportItemLocationPackageEntity ep " +
        "where ep.exportItemId = ie.id " +
        "and ep.gdnCode = :gdnCode)"
    )
    List<ItemExportEntity> findAllWhereExistsInGdn(String gdnCode);

    @Query(
        value = "select ie.id " +
        "from ItemExportEntity ie " +
        "where ie.productCode = :productCode " +
        "and ie.exportRequestCode = :exportRequestCode " +
        "and ie.isActive = true"
    )
    Integer getIdByProductCodeAndExportRequestCode(
        @Param("productCode") String productCode,
        @Param("exportRequestCode") String exportRequestCode
    );

    @Query(
        "select sum(ie.issuedQuantity) " +
        "from ItemExportEntity ie " +
        "where ie.isActive = true " +
        "and ie.gdnCode = :gdnCode " +
        "and ie.itemCode = :itemCode"
    )
    Double getSumIssuedQuantity(@Param("gdnCode") String gdnCode, @Param("itemCode") String itemCode);
}
