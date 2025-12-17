package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.StockLocationDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StockLocationCustomRepository {
    Page<StockLocationDTO> getAllByWarehouseCode(PageFilterInput<StockLocationDTO> input, Pageable pageable);
}
