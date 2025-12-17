package com.facenet.wms.repository;

import com.facenet.wms.domain.GrnEntity;
import com.facenet.wms.service.dto.GrnDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;

public interface GrnRepository extends JpaRepository<GrnEntity, Integer> {

    GrnEntity findByGrnCode(String grnCode);

    @Query(value = "SELECT * FROM wms_grn g WHERE g.is_active = true AND g.status = 1", nativeQuery = true)
    Page<GrnEntity> getAllByStatus(PageFilterInput<GrnDTO> input , Pageable pageable);

    GrnEntity findTopByOrderByIdDesc();
    @Query(value = "select count(g) from GrnEntity g where g.isActive = true and g.createdAt between ?1 and ?2")
    Integer countAll(Instant startAt, Instant endAt);

    GrnEntity findByInventoryFormCodeAndIsActiveTrue(String inventoryForm);

    boolean existsByGrnCodeAndIsActiveTrue(String grnCode);

    @Query("select count(g) from GrnEntity g where  g.importType = 1 and g.createdAt between ?1 and ?2")
    Integer countGrnPo(Instant startAt, Instant endAt);

    @Query("select count(g) from GrnEntity g where g.importType = 2 and g.createdAt between ?1 and ?2")
    Integer countGrnTp(Instant startAt, Instant endAt);

    @Query("select count(g) from GrnEntity g where g.importType = 6 and g.createdAt between ?1 and ?2")
    Integer countGrnOther(Instant startAt, Instant endAt);

}
