package com.facenet.wms.repository;

import com.facenet.wms.domain.ExportRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;


public interface ExportRequestRepository extends JpaRepository<ExportRequestEntity, Integer> {
    ExportRequestEntity findTopByOrderByIdDesc();

    ExportRequestEntity findByExportRequestCodeAndIsActiveTrue(String exportRequestCode);
    @Query(value = "select count(g) from ExportRequestEntity g where g.isActive = true and g.createdAt between ?1 and ?2")
    Integer countAll(Instant startAt, Instant endAt);

    ExportRequestEntity findByWoCodeAndIsActiveTrue(String woCode);

    Optional<ExportRequestEntity> findByExportRequestCodeAndIsActive(String exportRequestCode, boolean bool);
}
