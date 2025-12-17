package com.facenet.wms.repository;

import com.facenet.wms.domain.FileDataEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileDataRepository extends JpaRepository<FileDataEntity, Integer> {
    List<FileDataEntity> findByImportRequestCodeAndTypeAndIsActiveTrue(String code, Integer type);
    List<FileDataEntity> findByNoteCodeAndTypeAndIsActiveTrue(String code, Integer type);
    FileDataEntity findByIdAndIsActiveTrue(Integer id);

}
