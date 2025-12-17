package com.facenet.wms.repository;

import com.facenet.wms.domain.EmailConfigurationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailConfigurationRepository extends JpaRepository<EmailConfigurationEntity, Integer> {
}
