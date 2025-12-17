package com.facenet.wms.repository;

import com.facenet.wms.domain.LocationItemTransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationItemTransferRepository extends JpaRepository<LocationItemTransferEntity, Integer> {}
