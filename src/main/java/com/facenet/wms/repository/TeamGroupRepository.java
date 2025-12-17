package com.facenet.wms.repository;

import com.facenet.wms.domain.TeamGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamGroupRepository extends JpaRepository<TeamGroupEntity, Integer> {
    List<TeamGroupEntity> findAllByIsActiveIsTrue();
}
