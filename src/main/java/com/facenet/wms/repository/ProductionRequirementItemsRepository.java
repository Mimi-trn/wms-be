package com.facenet.wms.repository;

import com.facenet.wms.domain.ProductionRequirementItemsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionRequirementItemsRepository extends JpaRepository<ProductionRequirementItemsEntity, Integer> {
    @Query(value = "select max(p.techFormId) from ProductionRequirementItemsEntity p")
    Integer findLatestTechFormId();

    List<ProductionRequirementItemsEntity> findAllByIsHolded(Boolean isHolded);
    List<ProductionRequirementItemsEntity> findAllByTechFormId(Integer techFormId);
    Boolean existsByTechFormIdAndMaterialCodeIgnoreCase(Integer techFormId, String materialCode);
    ProductionRequirementItemsEntity findByMaterialCodeAndTechFormCode(String materialCode, String techFormCode);
    List<ProductionRequirementItemsEntity> findAllByTechFormCode(String techFormCode);

}
