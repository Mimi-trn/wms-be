package com.facenet.wms.repository;

import com.facenet.wms.domain.ReasonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReasonRepository extends JpaRepository<ReasonEntity, Integer> {
    List<ReasonEntity> findByGrnCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(String grnCode, Integer type);

    List<ReasonEntity> findByImportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(String importRequestCode, Integer type);

    List<ReasonEntity> findByExportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(String exportRequestCode, Integer type);

    List<ReasonEntity> findByGdnCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(String gdnCode, Integer type);


}
