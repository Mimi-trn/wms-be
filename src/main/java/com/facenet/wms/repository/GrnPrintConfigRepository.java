package com.facenet.wms.repository;

import com.facenet.wms.domain.WmsGrnPrintConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface GrnPrintConfigRepository extends JpaRepository<WmsGrnPrintConfigEntity, Integer> {
    @Query(value = "SELECT ip from WmsGrnPrintConfigEntity ip WHERE ip.isActive = 1 ORDER BY ip.id DESC LIMIT 1", nativeQuery = true)
    List<WmsGrnPrintConfigEntity> findOneByIsActive();


}
