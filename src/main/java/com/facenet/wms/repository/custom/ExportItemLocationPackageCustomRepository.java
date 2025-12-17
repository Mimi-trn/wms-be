package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.ExportItemLocationPackageDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface ExportItemLocationPackageCustomRepository {
    List<ExportItemLocationPackageDTO> getExportItemLocationPackageForGdn(Integer exportItemId, String gdnCode);
    Page<ExportItemLocationPackageDTO> getExportItemLocationPackageForPickup(Integer exportItemId, String gdnCode, String locationCode, Pageable pageable);
}
