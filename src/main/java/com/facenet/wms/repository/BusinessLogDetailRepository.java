package com.facenet.wms.repository;

import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessLogDetailRepository extends JpaRepository<WmsBusinessDetailLogEntity,Long> {
}
