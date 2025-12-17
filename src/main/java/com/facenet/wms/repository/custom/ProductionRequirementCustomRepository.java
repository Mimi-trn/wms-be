package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.ProductionRequirementsEntity;
import com.facenet.wms.service.dto.ProductionRequirementsDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductionRequirementCustomRepository {
    Page<ProductionRequirementsEntity> getAll(PageFilterInput<ProductionRequirementsDTO> input, Pageable pageable);
}
