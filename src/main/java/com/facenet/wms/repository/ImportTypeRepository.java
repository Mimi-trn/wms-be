package com.facenet.wms.repository;

import com.facenet.wms.domain.ImportTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ImportTypeRepository extends JpaRepository<ImportTypeEntity, Integer> {
    //1: nhập kho mua hàng
    //2: nhập kho thành phẩm
    //3: Nhập kho NVL dư thừa
    //4: Nhập kho hàng ký gửi
    //5: Nhập kho hàng bán bị trả lại
    //6: Nhập kho khác
    @Query("SELECT it from ImportTypeEntity it WHERE it.importTypeId = 2 or it.importTypeId = 3 or it.importTypeId = 4 or it.importTypeId = 6")
    List<ImportTypeEntity> findAllByImportTypeForQcer();

    @Query("SELECT it from ImportTypeEntity it WHERE it.importTypeId = 4 or it.importTypeId = 5 or it.importTypeId = 6")
    List<ImportTypeEntity> findAllByImportTypeForSaler();

    @Query("SELECT it from ImportTypeEntity it WHERE it.importTypeId = 1 or it.importTypeId = 6")
    List<ImportTypeEntity> findAllByImportTypeForBuyer();

    ImportTypeEntity findImportTypeByImportTypeId(Integer id);

    @Query("select i.importTypeName from ImportTypeEntity i where i.importTypeId = :id")
    String getImportTypeName(@Param("id") Integer id);
}
