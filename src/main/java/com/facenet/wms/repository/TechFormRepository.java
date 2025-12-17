package com.facenet.wms.repository;

import com.facenet.wms.domain.TechFormsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TechFormRepository extends JpaRepository<TechFormsEntity, Integer> {
    @Query(value = "select t from TechFormsEntity t where t.status >= 4")
    List<TechFormsEntity> getTechFormToUpdateWhStatus();

    TechFormsEntity findByTechFormCodeAndIsActiveTrue(String techFormCode);
}
