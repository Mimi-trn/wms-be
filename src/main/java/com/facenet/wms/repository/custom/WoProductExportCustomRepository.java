package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.WorkOrderDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface WoProductExportCustomRepository {
    Page<WorkOrderDTO> getAllProduct(PageFilterInput<WorkOrderDTO> filterInput, Pageable pageable);
}
