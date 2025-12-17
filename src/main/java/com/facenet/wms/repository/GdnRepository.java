package com.facenet.wms.repository;

import com.facenet.wms.domain.GdnEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


@Repository
public interface GdnRepository extends JpaRepository<GdnEntity, Integer> {
    GdnEntity findTopByOrderByIdDesc();

    GdnEntity findByGdnCodeAndIsActiveTrue(String gdnCode);
    @Query(value = "select count(g) from GdnEntity g where g.isActive = true and g.createdAt between ?1 and ?2")
    Integer countAll(Instant startAt, Instant endAt);
    GdnEntity findByInventoryFormCodeAndIsActiveTrue(String inventoryFormCode);
    List<GdnEntity> findAllByWoCodeAndIsActiveTrue(String woCode);

    boolean existsByGdnCodeAndIsActiveTrue(String gdnCode);

    @Query("select count(g) from GdnEntity g where g.isActive = true and g.exportType = 1 and g.createdAt between ?1 and ?2")
    Integer countGDNNvl(Instant startAt, Instant endAt);

    @Query("select count(g) from GdnEntity g where g.isActive = true and g.exportType = 3 and g.createdAt between ?1 and ?2")
    Integer countGDNOther(Instant startAt, Instant endAt);

}
