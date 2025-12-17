package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.LocationPackageDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface LocationPackageCustomRepository {
    Page<LocationPackageDTO> getAll(PageFilterInput<LocationPackageDTO> input, Pageable pageable);

    //Lấy danh sách kiện có vị trí cho xem chi tiết phiếu
    List<LocationPackageDTO> getListByPackageId(Integer packageId);

    List<LocationPackageDTO> getListLocationSAP(String grnCode, Integer packageId);


}
