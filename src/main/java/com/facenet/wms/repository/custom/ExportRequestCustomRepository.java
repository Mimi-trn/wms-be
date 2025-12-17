package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.ExportRequestDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExportRequestCustomRepository {

    Page<ExportRequestDTO> getAll(PageFilterInput<ExportRequestDTO> input, Pageable pageable);

    ExportRequestDTO getExportRequestDetail(String exportRequestCode);

}
