package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.service.dto.LocationDTO;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LocationCustomRepository {
    Page<LocationEntity> getLocation(PageFilterInput<LocationDTO> input, Pageable pageable);
    Page<LocationDTO> getTotalPrice();
    Page<LocationDTO> getSmallestLocation(PageFilterInput<LocationDTO> input);
    Page<StockDTO> getStockInStore(PageFilterInput<StockDTO> input, Pageable pageable);
}
