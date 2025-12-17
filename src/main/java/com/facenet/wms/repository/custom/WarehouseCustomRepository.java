package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.WarehouseEntity;
import com.facenet.wms.service.dto.WarehouseDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WarehouseCustomRepository {
    Page<WarehouseEntity> getAll(PageFilterInput<WarehouseDTO> input, Pageable pageable);
}
