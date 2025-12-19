package com.facenet.wms.repository;

import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.service.dto.StockDTO;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<ItemEntity, Integer> {

    @Query("""
            SELECT i.productCode, v.vendorName, SUM(i.actualQuantity)
            FROM ItemEntity i
            JOIN VendorEntity v ON i.vendorCode = v.vendorCode
            WHERE i.importDate BETWEEN :start AND :end
            GROUP BY i.productCode, i.vendorCode
        """)
    List<Object[]> totalImport(@Param("start") Instant start, @Param("end") Instant end);

    @Query("""
        SELECT i.productCode, v.vendorName, SUM(i.actualQuantity)
        FROM ItemEntity i
        JOIN VendorEntity v ON i.vendorCode = v.vendorCode
        GROUP BY i.productCode, i.vendorCode
        """)
    List<Object[]> totalImportAll();

    List<ItemEntity> findAllByImportRequestCodeAndConclusionIsNull(String importRequestCode);

    @Query(
        "select i.supplierName from ItemEntity i where exists (select 1 from PackageEntity p where p.itemId = i.id and p.grnCode = :grnCode) group by i.supplierName"
    )
    List<String> findAllSupplierByGrnCode(@Param("grnCode") String grnCode);

    List<ItemEntity> findAllByImportRequestCodeAndIsActiveTrue(String importRequestCode);

    @Query(
        "select i from ItemEntity i where i.importRequestCode = :importRequestCode and i.grnCode is null and i.status <> 3"
    )
    List<ItemEntity> findItemOrigin(@Param("importRequestCode") String importRequestCode);

    List<ItemEntity> findAllByImportRequestCodeAndGrnCodeNullAndIsActiveTrue(String importRequestCode);

    ItemEntity findAllByImportRequestCodeAndProductCodeAndGrnCodeNullAndIsActiveTrue(String importRequestCode, String productCode);

    @Query("SELECT SUM(i.actualQuantity) FROM ItemEntity i WHERE i.importRequestCode = :importRequestCode AND i.productCode = :productCode")
    Double slgTon(@Param("importRequestCode") String importRequestCode, @Param("productCode") String productCode);

    @Query(
        "select i from ItemEntity i where exists (select 1 from PackageEntity p where p.itemId = i.id and p.grnCode = :grnCode and p.isActive = true) and i.isActive = true "
    )
    List<ItemEntity> findAllByGrnCodeAndIsActiveTrue(@Param("grnCode") String grnCode);

    ItemEntity findByIdAndIsActiveTrue(Integer id);

    ItemEntity findByImportRequestCodeAndIsActiveTrue(String importRequestCode);

    ItemEntity findByImportRequestCodeAndAndProductCodeAndIsActiveTrue(String importRequestCode, String productCode);

    @Query(
        value = "select exists (select 1 from ItemEntity i where i.importRequestCode = :importRequestCode and i.status = :status and i.isActive = true )"
    )
    Boolean isItemExistsByStatus(@Param("importRequestCode") String importRequestCode, @Param("status") Integer status);

    ItemEntity findByProductCodeAndConsignmentContractCodeAndIsActive(String productCode, String consignmentContractCode, Boolean isActive);

    List<ItemEntity> findAllByImportRequestCodeAndStatusAndIsActiveTrue(String importRequestCode, Integer status);

    List<ItemEntity> findAllByImportRequestCodeAndGrnCodeNullAndStatusAndIsActiveTrue(String importRequestCode, Integer status);

    List<ItemEntity> findAllByInventoryRequestCodeIgnoreCaseAndIsActiveTrue(String inventoryRequestCode);

    List<ItemEntity> findAllByInventoryStatusLessThanAndIsActiveTrue(Integer status);

    List<ItemEntity> findAllByInventoryFormCodeAndInventoryStatusAndIsActiveTrue(String inventoryFormCode, Integer inventoryStatus);

    @Query("select count(i) from ItemEntity i where i.importRequestCode = :importRequestCode and i.status > 1 and i.isActive = true")
    Integer qcCountByIqcCode(@Param("importRequestCode") String importRequestCode);

    Integer countByImportRequestCodeAndIsActiveTrue(String importRequestCode);

    @Query(
        "select exists (" +
            "select 1 from ItemEntity i " +
            "where i.importRequestCode = :importRequestCode " +
            "and i.openQuantity > 0 " +
            "and i.isActive = true )"
    )
    Boolean checkIfItemHaveOpenQuantityExists(@Param("importRequestCode") String importRequestCode);

    @Query("select i.id from ItemEntity i where i.isActive = true and i.inventoryRequestCode = ?1")
    List<Integer> findAllItemIdByInventoryRequestCode(String inventoryRequestCode);

    @Query("select i from ItemEntity i where i.isActive = true and i.inventoryFormCode = ?1 and i.inventoryStatus is null")
    List<ItemEntity> findItemHaveInventoryStatusIsNull(String inventoryFormCode);

    ItemEntity findByInventoryFormCodeAndProductCodeAndIsActiveTrue(String importRequestCode, String productCode);

    @Query(
        value = "select new com.facenet.wms.service.dto.StockDTO(i.productCode, i.itemName) from ItemEntity i where i.consignmentContractCode is null and i.isActive = true and i.status = 4 group by i.productCode"
    )
    Page<StockDTO> findAllStockProductCode(Pageable pageable);

    @Modifying
    @Query("update ItemEntity set isActive = false where importRequestCode = :importRequestCode")
    void deleteAllByImportRequestCode(@Param("importRequestCode") String importRequestCode);

    @Query(
        value = "SELECT i.product_code, SUM(i.request_quantity) FROM wms_items i WHERE i.import_request_code LIKE '%YCNKQMS%' AND i.is_active IS TRUE AND (:productCodeList is null or i.product_code IN :productCodeList) GROUP BY i.product_code",
        nativeQuery = true
    )
    List<Object[]> getFinalQcQuantity(@Param("productCodeList") List<String> productCodeList);

    @Query("""
            SELECT
                i.productCode,
                ig.itemName,
                ig.unit,
                v.vendorName,
                ig.itemGroupName,
                SUM(i.requestQuantity),
                SUM(i.actualQuantity)
            FROM ItemEntity i
            JOIN VendorEntity v ON i.vendorCode = v.vendorCode
            JOIN ItemGroupEntity ig ON ig.itemCode = i.productCode
            JOIN GrnEntity g ON i.grnCode = g.grnCode
            WHERE i.actualQuantity != 0 AND g.poCode is not null AND i.createdAt BETWEEN :start AND :end and i.grnCode is not null AND (:vendorCode IS NULL OR :vendorCode = '' OR i.vendorCode = :vendorCode )
            GROUP BY
                i.productCode,
                ig.itemName,
                ig.unit,
                v.vendorName,
                ig.itemGroupName
        """)
    List<Object[]> findAllForPoReportWithDate(
        @Param("start") Instant start,
        @Param("end") Instant end,
        @Param("vendorCode") String vendorCode
    );

    @Query("""
            SELECT
                i.productCode,
                ig.itemName,
                ig.unit,
                v.vendorName,
                ig.itemGroupName,
                SUM(i.requestQuantity),
                SUM(i.actualQuantity)
            FROM ItemEntity i
            JOIN VendorEntity v ON i.vendorCode = v.vendorCode
            JOIN ItemGroupEntity ig ON ig.itemCode = i.productCode
            JOIN GrnEntity g ON i.grnCode = g.grnCode
            WHERE i.actualQuantity != 0 AND g.poCode is not null AND i.grnCode is not null AND (:vendorCode IS NULL OR :vendorCode = '' OR i.vendorCode = :vendorCode )
            GROUP BY
                i.productCode,
                ig.itemName,
                ig.unit,
                v.vendorName,
                ig.itemGroupName
        """)
    List<Object[]> findAllForPoReport(@Param("vendorCode") String vendorCode);

}
