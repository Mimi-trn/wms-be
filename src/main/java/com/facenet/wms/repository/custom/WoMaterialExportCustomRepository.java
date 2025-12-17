package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.WorkOrderItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WoMaterialExportCustomRepository {
    Page<WorkOrderItemDTO> getAllMaterial(PageFilterInput<WorkOrderItemDTO> filterInput, Pageable pageable);

}
