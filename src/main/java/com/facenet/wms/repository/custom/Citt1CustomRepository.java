package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.Citt1Entity;
import com.facenet.wms.service.dto.CoittDTO;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface Citt1CustomRepository {
    Page<Citt1Entity> getAll(PageFilterInput2<CoittDTO> input, Pageable pageable);
}
