package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.EmailConfigurationDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailConfigurationCustomRepository {
    Page<EmailConfigurationDTO> getAll(PageFilterInput<EmailConfigurationDTO> input, Pageable pageable);
}
