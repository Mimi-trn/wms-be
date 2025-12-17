package com.facenet.wms.repository;

import com.facenet.wms.domain.WmsOwtr;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwtrRepository extends JpaRepository<WmsOwtr, Integer> {
    WmsOwtr findByTransferCode(String transferCode);

    boolean existsByTransferCodeAndIsActiveTrue(String transferCode);
}
