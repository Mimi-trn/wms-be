package com.facenet.wms.repository;

import com.facenet.wms.domain.ColumnPropertyEntity;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ColumnPropertyRepository extends JpaRepository<ColumnPropertyEntity, Integer> {

//    @Query(
//        "select new com.facenet.wms.service.dto.KeyDictionaryDTO(c.keyName, k.keyTitle, c.width, c.check, c.dataType, c.entityType, c.index) " +
//            "from ColumnPropertyEntity c join KeyDictionaryEntity k on k.keyName = c.keyName " +
//            "where c.entityType = :entityType and c.isActive = true order by c.index asc"
//    )
//    List<KeyDictionaryDTO> getAllPropertyByEntityType(@Param("entityType") Integer entityType);
}
