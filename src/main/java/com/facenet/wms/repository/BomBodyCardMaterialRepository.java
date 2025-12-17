package com.facenet.wms.repository;

import com.facenet.wms.domain.BomBodyCardMaterialsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface BomBodyCardMaterialRepository extends JpaRepository<BomBodyCardMaterialsEntity, Integer> {

    @Query(value = "select tf.id from BomBodyCardMaterialsEntity bbcm " +
        "join BomBodyCardsEntity bbc on bbcm.bomBodyCardId = bbc.id " +
        "join ProductionRequirementsEntity pr on bbc.id = pr.bomBcId " +
        "join TechFormsEntity tf on pr.techFormId = tf.id " +
        "where bbcm.id = ?1")
    Integer getTechFormIdOfMaterial(Integer id);
}
