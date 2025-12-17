package com.facenet.wms.repository;

import com.facenet.wms.domain.WTREntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WtrRepository extends JpaRepository<WTREntity, Integer> {
    WTREntity findByWtrCode(String wtrCode);
    WTREntity findTopByOrderByIdDesc();
}
