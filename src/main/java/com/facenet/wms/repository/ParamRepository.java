package com.facenet.wms.repository;

import com.facenet.wms.domain.ParamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParamRepository extends JpaRepository<ParamEntity, Integer> {
    List<ParamEntity> findByParamCode(String code);
    List<ParamEntity> findByParamValueIgnoreCase(String name);
    ParamEntity findByParamId(Integer id);
}
