package com.facenet.wms.repository;

import com.facenet.wms.domain.VendorCoittEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface VendorCoittRepository extends JpaRepository<VendorCoittEntity, Integer> {
}
