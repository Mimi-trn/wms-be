package com.facenet.wms.repository;

import com.facenet.wms.domain.ApproverEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApproverRepository extends JpaRepository<ApproverEntity, Integer> {
    List<ApproverEntity> findAllByIsActiveIsTrue();
}
