package com.facenet.wms.repository;

import com.facenet.wms.domain.ImportRequestEntity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ImportRequestRepository extends JpaRepository<ImportRequestEntity, Integer> {
    List<ImportRequestEntity> findByImportRequestCodeAndIsActiveTrue(String code);

    ImportRequestEntity findTopByOrderByIdDesc();

    @Query(value = "SELECT ip FROM ImportRequestEntity ip WHERE ip.status = 5")
    List<ImportRequestEntity> findByStatus();

    List<ImportRequestEntity> findAllByImportRequestCodeAndStatus(String code, Integer status);
    List<ImportRequestEntity> findByPoCode(@Param("poCode") String poCode);

    @Query(
        value = "SELECT * FROM wms_import_request ip WHERE ip.import_request_code = :importRequestCode AND (ip.status = 9 OR ip.status = 7)",
        nativeQuery = true
    )
    List<ImportRequestEntity> findByImportRequestCodeToApproved(@Param("importRequestCode") String importRequestCode);

    long count();

    @Query(value = "select count(g) from ImportRequestEntity g where g.isActive = true and g.createdAt between ?1 and ?2")
    Integer countAll(Instant startAt, Instant endAt);

    ImportRequestEntity findByIdAndIsActiveTrue(Integer id);
    @Query("SELECT SUM(i.requestQuantity) FROM ItemEntity i " +
        "JOIN ImportRequestEntity ir ON i.importRequestCode = ir.importRequestCode " +
        "WHERE ir.sellOrderProduct IN :sellOrderProducts AND ir.importType = 2")
    Double findTotalRequestQuantityBySellOrderProducts(@Param("sellOrderProducts") List<String> sellOrderProducts);

    Optional<ImportRequestEntity> findByImportRequestCode(String importRequestCode);

    List<ImportRequestEntity> findByWoCode(String woCode);
}
