package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.CoittCitt1ViewEntity;
import com.facenet.wms.service.dto.CoittDTO;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CoittCitt1ViewRepositoryCustom {
    Page<CoittCitt1ViewEntity> getAll(PageFilterInput2<CoittDTO> input, Pageable pageable);
}
