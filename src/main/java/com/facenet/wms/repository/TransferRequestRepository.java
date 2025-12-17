package com.facenet.wms.repository;

import com.facenet.wms.domain.TransferRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferRequestRepository extends JpaRepository<TransferRequestEntity, Integer> {
    TransferRequestEntity findTopByOrderByIdDesc();

    TransferRequestEntity findByTransferRequestCodeAndIsActiveTrue(String transferRequestCode);
}
