package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.ConsignmentContractDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ConsignmentContractCustomRepositorty {
    Page<ConsignmentContractDTO> getAll(PageFilterInput<ConsignmentContractDTO> input, Pageable pageable);
}
