package com.facenet.wms.repository;

import com.facenet.wms.domain.LocationWarehouseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationWarehouseRepository extends JpaRepository<LocationWarehouseEntity, String> {
    List<LocationWarehouseEntity> findAllByLocationId(Integer locationId);
}
