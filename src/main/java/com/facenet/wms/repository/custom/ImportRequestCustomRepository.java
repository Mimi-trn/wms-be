package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.WmsImportRequestDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface ImportRequestCustomRepository {
    Page<WmsImportRequestDTO> getAll(PageFilterInput<WmsImportRequestDTO> input, Pageable pageable, Boolean isProcess, Integer type);

    WmsImportRequestDTO getImportRequestDetail(String importRequestCode);
}
