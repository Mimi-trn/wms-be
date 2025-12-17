package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.WtrDTO;
import com.facenet.wms.service.dto.WtrFilterDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WtrCustomRepository {
    Page<WtrDTO> getAll(PageFilterInput<WtrFilterDTO> input, Pageable pageable);
}
