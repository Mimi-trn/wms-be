package com.facenet.wms.repository;

import com.facenet.wms.domain.WoProductExportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface WoProductExportRepository extends JpaRepository<WoProductExportEntity, Integer> {
    WoProductExportEntity findByIdAndIsActiveTrue(Integer id);

    WoProductExportEntity findByWoCodeAndProductCodeAndIsActiveTrue(String woCode, String productCode);

    //giong cai tren nhung là chuẩn bị cho lỗi duplicate bản ghi
    WoProductExportEntity findFirstByWoCodeAndProductCodeAndIsActiveTrue(String woCode, String productCode);
}
