package com.facenet.wms.repository;

import com.facenet.wms.domain.WoMaterialExportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface WoMaterialExportRepository extends JpaRepository<WoMaterialExportEntity, Integer> {
    WoMaterialExportEntity findByIdAndIsActiveTrue(Integer id);
    WoMaterialExportEntity findFirstByProductCodeAndWoCode(String productCode, String woCode);
    List<WoMaterialExportEntity> findAllByWoCodeAndIsActiveIsTrue(String woCode);
}
