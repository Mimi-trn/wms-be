package com.facenet.wms.repository;

import com.facenet.wms.domain.VendorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VendorRepository extends JpaRepository<VendorEntity, Integer> {

    List<VendorEntity> findAllByIsActiveIsTrue();

    VendorEntity findByVendorCode(String vendorCode);
}
