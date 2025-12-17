package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.GdnDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GdnCustomRepository {
    Page<GdnDTO> getAll(PageFilterInput<GdnDTO> input, Pageable pageable);

    GdnDTO getGdnDetail(String gdnCode);

}
