package com.facenet.wms.repository;

import com.facenet.wms.domain.PurchaseOrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItemEntity, Integer> {
    List<PurchaseOrderItemEntity> findAllByPoCodeAndIsActiveTrue(String poCode);

    List<PurchaseOrderItemEntity> findAllByPoCodeAndStatusAndIsActiveTrue(String poCode, Integer status);

    PurchaseOrderItemEntity findByIdAndPoCodeAndIsActiveTrue(Integer id, String poCode);

    PurchaseOrderItemEntity findByIdAndIsActiveTrue(Integer id);

    @Modifying
    @Query("update PurchaseOrderItemEntity set openQuantity = openQuantity - :qcQuantity where id = :id")
    void updateOpenQuantityById(@Param("id") Integer id, @Param("qcQuantity") Double qcQuantity);
}
