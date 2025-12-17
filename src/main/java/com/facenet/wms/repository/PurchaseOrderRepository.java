package com.facenet.wms.repository;

import com.facenet.wms.domain.PurchaseOrderEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrderEntity, Integer> {
    Boolean existsByPoCode(String poCode);

    @Query("SELECT p from PurchaseOrderEntity p where p.poCode = :poCode and p.status != 0")
    List<PurchaseOrderEntity> findByPoCode(@Param("poCode") String poCode);

    @Query("SELECT p from PurchaseOrderEntity p where p.poCode = :poCode")
    List<PurchaseOrderEntity> findAllByPoCode(@Param("poCode") String poCode);

    @Query("SELECT p from PurchaseOrderEntity p where p.prCode = :prCode and p.status != 0")
    List<PurchaseOrderEntity> findByPrCode(@Param("prCode") String prCode);

    List<PurchaseOrderEntity> findByStatus(Integer status);

    @Query(value = "SELECT * FROM wms_purchase_order po WHERE po.status = ?1 AND " +
        "NOT EXISTS (SELECT * FROM wms_import_request r WHERE r.po_code = po.po_code)", nativeQuery = true)
    List<PurchaseOrderEntity> findAvailableByStatus(Integer status);

    @Query(value = "SELECT COUNT(*) FROM wms_purchase_order p WHERE date(p.created_at + interval '7 hours') = current_date", nativeQuery = true)
    Integer countAllByCreatedAt();


    @Query("select p from PurchaseOrderEntity p where p.id = :id and p.status = 0")
    PurchaseOrderEntity findByIdAndStatus(@Param("id") Integer id);

    @Query("SELECT p from PurchaseOrderEntity p where p.poCode = :poCode and p.id != :id")
    List<PurchaseOrderEntity> ifPoCodeAvailableForDraft(@Param("poCode") String poCode, @Param("id") Integer id);
}
