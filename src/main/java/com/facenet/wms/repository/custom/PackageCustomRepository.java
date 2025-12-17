package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.ApsMksItemsDTO;
import com.facenet.wms.service.dto.PackageDTO;
import com.facenet.wms.service.dto.QmsMksItemsDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PackageCustomRepository {
    Page<PackageDTO> getAll(PageFilterInput<PackageDTO> input, Pageable pageable);

    List<PackageDTO> getListByGrnCodeAndItemId(String grnCode, Integer itemId);

    List<PackageDTO> getListByGrnCodeMobileV1(String grnCode);

    PackageDTO getPackageByIdForStorageRequest(Integer id);

    List<QmsMksItemsDTO> getTotalProductImportQuantityByWoCodeQms(String woCode);

    List<ApsMksItemsDTO> getTotalProductImportQuantityGroupByWoCodeAps();
}
