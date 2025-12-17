package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.ProductOrderDTO;
import com.facenet.wms.service.dto.ProductOrderDetailDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductOrderCustomRepository {
    Page<ProductOrderDTO> getAllPO(PageFilterInput<ProductOrderDTO> input, Pageable pageable);
    Page<ProductOrderDetailDTO> getPODetail(PageFilterInput<ProductOrderDetailDTO> input, Pageable pageable);
}
