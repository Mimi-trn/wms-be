package com.facenet.wms.repository;

import com.facenet.wms.domain.LocationItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationItemRepository extends JpaRepository<LocationItemEntity, Integer>
{
    boolean existsByLocationCodeAndItemCode(String locationCode, String itemCode);

    List<LocationItemEntity> findByItemCode(String itemCode);
}
