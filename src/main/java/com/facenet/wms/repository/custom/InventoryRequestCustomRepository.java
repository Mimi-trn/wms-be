package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.InventoryRequestDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InventoryRequestCustomRepository {
    Page<InventoryRequestDTO> getAll(PageFilterInput<InventoryRequestDTO> input, Pageable pageable);
}
