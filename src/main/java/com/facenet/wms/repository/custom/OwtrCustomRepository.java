package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.OwtrDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OwtrCustomRepository {
    Page<OwtrDTO> getAll(PageFilterInput<OwtrDTO> input, Pageable pageable);

    OwtrDTO getDetail(String transferCode);
}
