package com.facenet.wms.repository;

import com.facenet.wms.domain.StockLocationEntity;
import com.facenet.wms.service.dto.ListLocationDTO;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockLocationRepository extends JpaRepository<StockLocationEntity, Integer> {
    @Query(
        "SELECT new com.facenet.wms.service.dto.ListLocationDTO(" +
        "s.id, s.itemCode, s.itemName, s.locationCode, s.locationName, " +
        "s.uom, s.stockLocationQuantity) " +
        "FROM StockLocationEntity s " +
        "WHERE s.warehouseCode = :warehouseCode AND s.itemCode = :itemCode"
    )
    List<ListLocationDTO> findLocationsByWarehouseAndItem(@Param("warehouseCode") String warehouseCode, @Param("itemCode") String itemCode);

    Optional<StockLocationEntity> findFirstByWarehouseCodeAndItemCode(String warehouseCode, String itemCode);
    StockLocationEntity findTop1ByLocationCode(String locationCode);

    Optional<StockLocationEntity> findByLocationCodeAndItemCodeAndIsActiveTrue(String locationCode, String itemCode);

    @Query("select s.stockLocationQuantity from StockLocationEntity s where s.locationCode = :locationCode AND s.itemCode = :itemCode ")
    Double findStock(@Param("locationCode") String locationCode, @Param("itemCode") String itemCode);

    @Query(value = """
    SELECT
        MAX(id) AS id,
        warehouse_code,
        warehouse_name,
        item_code,
        item_name,
        item_group,
        SUM(stock_location_quantity) AS stock_location_quantity,
        uom
    FROM wms_stock_location
    WHERE is_active = TRUE
    GROUP BY warehouse_code, item_code, warehouse_name, item_name, item_group, uom
    LIMIT :limit OFFSET :offset
    """, nativeQuery = true)
    List<Object[]> findGroupedWithPaging(@Param("limit") int limit, @Param("offset") long offset);

    @Query(value = """
    select
        wsl.id,
        wsl.item_code,
        wsl.item_name,
        wsl.item_group,
        wsl.warehouse_code,
        wsl.warehouse_name,
        wsl.description,
        wsl.uom,
        wsl.is_active,
        sum(wsl.stock_location_quantity) as stock_location_quantity,
        wsl.location_code,
        wsl.location_name,
        wsl.total_stock_quantity
    from wms_stock_location wsl
    where
        wsl.warehouse_code = :warehouseCode
        and (:itemCode is null or lower(wsl.item_code) like concat('%', lower(:itemCode), '%'))
        and (:common is null or :common = '' or lower(wsl.item_code) like concat('%', lower(:common), '%'))
    group by wsl.item_code, wsl.item_name, wsl.warehouse_code
    """,
        countQuery = """
    select count(*) from (
        select 1
        from wms_stock_location wsl
        where
            wsl.warehouse_code = :warehouseCode
            and (:itemCode is null or lower(wsl.item_code) like concat('%', lower(:itemCode), '%'))
            and (:common is null or :common = '' or lower(wsl.item_code) like concat('%', lower(:common), '%'))
        group by wsl.item_code, wsl.item_name, wsl.warehouse_code
    ) as count_query
    """,
        nativeQuery = true)
    Page<StockLocationEntity> findAllStock(
        @Param("warehouseCode") String warehouseCode,
        @Param("itemCode") String itemCode,
        @Param("common") String common,
        Pageable pageable
    );

    List<StockLocationEntity> findAllByItemCode(String itemCode);


}
