package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.GdnMobileV1DTO;
import com.facenet.wms.service.dto.GrnDTO;
import com.facenet.wms.service.dto.GrnMobileV1DTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GrnCustomRepository {
    Page<GrnDTO> getAll(PageFilterInput<GrnDTO> input, Pageable pageable);

    GrnDTO getDetail(String grnCode);


    Page<GrnMobileV1DTO> getListMobileV1(PageFilterInput<GrnMobileV1DTO> input, Pageable pageable);

    GrnMobileV1DTO getDetailMobileV1(String code);
    Page<GdnMobileV1DTO> getGdnListMobileV1(PageFilterInput<GdnMobileV1DTO> input, Pageable pageable);
    GdnMobileV1DTO getGdnDetailMobileV1(String code);
}
