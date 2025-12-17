package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.TransferRequestDTO;
import com.facenet.wms.service.dto.TransferRequestFilterDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferRequestRepositoryCustom {
    Page<TransferRequestDTO> getAllTransferRequests(PageFilterInput<TransferRequestFilterDTO> input, Pageable pageable);
}
