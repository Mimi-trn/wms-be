package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.PurchaseOrderEntity;
import com.facenet.wms.service.dto.custom.SearchPODTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PurchaseOrderCustomRepository {
    Page<PurchaseOrderEntity> getAll(PageFilterInput<SearchPODTO> input, Pageable pageable);

    Page<PurchaseOrderEntity> getAvailablePo(PageFilterInput<SearchPODTO> input, Pageable pageable);

}
