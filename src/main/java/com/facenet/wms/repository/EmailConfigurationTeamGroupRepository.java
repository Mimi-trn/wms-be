package com.facenet.wms.repository;

import com.facenet.wms.domain.EmailConfigurationTeamGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailConfigurationTeamGroupRepository extends JpaRepository<EmailConfigurationTeamGroupEntity, Integer> {

    List<EmailConfigurationTeamGroupEntity> findAllByEmailId(Integer emailId);

    @Query("select e.teamGroupName from EmailConfigurationTeamGroupEntity e where e.emailId = ?1 and e.type = ?2")
    List<String> findAllByEmailIdAndAndType(Integer emailId, Integer type);
}
