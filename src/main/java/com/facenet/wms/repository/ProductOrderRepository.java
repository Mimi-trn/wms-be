package com.facenet.wms.repository;

import com.facenet.wms.domain.ProductOrdersEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductOrderRepository extends JpaRepository<ProductOrdersEntity, Integer> {
    ProductOrdersEntity findByProductOrderCodeAndIsActiveTrue(String productOrderCode);
}
