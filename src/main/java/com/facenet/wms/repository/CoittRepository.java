package com.facenet.wms.repository;

import com.facenet.wms.domain.CoittEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CoittRepository extends JpaRepository<CoittEntity, Integer> {
    @Query("SELECT c.itemGroupCode from CoittEntity c group by c.itemGroupCode")
    List<Integer> findAllItemGroupCode();
}
