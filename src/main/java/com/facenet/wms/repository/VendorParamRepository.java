package com.facenet.wms.repository;

import com.facenet.wms.domain.VendorParamEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorParamRepository extends JpaRepository<VendorParamEntity, Integer> {
    VendorParamEntity findByVendorCodeAndProductCodeAndIsActiveTrue(String vendorCode, String productCode);
}
