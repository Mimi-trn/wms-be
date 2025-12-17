package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.InventoryFormDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InventoryFormCustomRepository {
    Page<InventoryFormDTO> getAll(PageFilterInput<InventoryFormDTO> input, Pageable pageable);
}
