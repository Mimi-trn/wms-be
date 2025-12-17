package com.facenet.wms.repository;

import com.facenet.wms.domain.WarningEntity;
import com.facenet.wms.repository.custom.WarningCustomRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WarningRepository extends JpaRepository<WarningEntity, Integer>, WarningCustomRepository {
    long count();
    WarningEntity findTopByOrderByIdDesc();
}
