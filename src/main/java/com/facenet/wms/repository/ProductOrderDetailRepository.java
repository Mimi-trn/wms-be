package com.facenet.wms.repository;

import com.facenet.wms.domain.ProductOrderDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductOrderDetailRepository extends JpaRepository<ProductOrderDetailEntity, Integer> {
    ProductOrderDetailEntity findByProductCodeAndProductOrderCodeAndIsActiveIsTrue(String productCode, String productOrderCode);

    List<ProductOrderDetailEntity> findAllByProductOrderCodeAndIsActiveTrue(String productOrderCode);
    List<ProductOrderDetailEntity> findAllByIsActiveTrueAndIsHoldedFalse();
}
