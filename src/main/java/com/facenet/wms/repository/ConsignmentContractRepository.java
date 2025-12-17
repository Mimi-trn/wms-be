package com.facenet.wms.repository;

import com.facenet.wms.domain.ConsignmentContractEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsignmentContractRepository extends JpaRepository<ConsignmentContractEntity, Integer> {
    ConsignmentContractEntity findByConsignmentContractCodeAndIsActive(String consignmentContractCode, Boolean isActive);
    Boolean existsAllByConsignmentContractCodeAndIsActive(String consignmentContractCode, Boolean isActive);

    @Query(value = "SELECT COUNT(*) FROM wms_consignment_contract c WHERE date(DATE_ADD(c.created_at, INTERVAL 7 HOUR)) = CURDATE()", nativeQuery = true)
    Integer countAllByCreatedAt();
}
