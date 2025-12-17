package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.WarningDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WarningCustomRepository {
    Page<WarningDTO> getAll(PageFilterInput<WarningDTO> input, Pageable pageable);
}
