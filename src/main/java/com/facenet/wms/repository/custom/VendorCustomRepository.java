package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.VendorDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VendorCustomRepository {
    Page<VendorDTO> getAllByItemCode(PageFilterInput<VendorDTO> input, Pageable pageable, String productCode);
}
