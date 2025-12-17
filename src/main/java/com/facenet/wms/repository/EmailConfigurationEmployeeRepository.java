package com.facenet.wms.repository;

import com.facenet.wms.domain.EmailConfigurationEmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailConfigurationEmployeeRepository extends JpaRepository<EmailConfigurationEmployeeEntity, Integer> {

    List<EmailConfigurationEmployeeEntity> findAllByEmailId(Integer emailId);

    @Query("select e.email from EmailConfigurationEmployeeEntity e where e.emailId = ?1 and e.type = ?2")
    List<String> findAllByEmailIdAndAndType(Integer emailId, Integer type);
}
