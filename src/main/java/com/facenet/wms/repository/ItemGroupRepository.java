package com.facenet.wms.repository;

import com.facenet.wms.domain.ItemGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemGroupRepository extends JpaRepository<ItemGroupEntity, Integer> {

    ItemGroupEntity findByItemCode(String itemCode);

    @Query("SELECT i FROM ItemGroupEntity i WHERE i.itemGroupName = 'NVL' OR i.itemGroupName = 'TP' ")
    List<ItemGroupEntity> findAllByItemCode();
}
