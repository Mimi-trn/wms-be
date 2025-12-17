package com.facenet.wms.service;

import com.facenet.wms.repository.OwtrRepository;
import com.facenet.wms.repository.custom.OwtrCustomRepository;
import com.facenet.wms.service.dto.OwtrDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class OwtrService {

    private static final Logger logger = LoggerFactory.getLogger(GdnService.class);

    @Autowired
    private OwtrRepository owtrRepository;

    @Autowired
    private OwtrCustomRepository owtrCustomRepository;

    public ResponseEntity<CommonResponse> getAll(PageFilterInput<OwtrDTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());

        Page<OwtrDTO> result = owtrCustomRepository.getAll(input, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<OwtrDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<CommonResponse> getDetail(String transferCode) {
        if (transferCode == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse().message("Missing input data"));
        }

        //boolean existedTransferCode = owtrRepository.existsByTransferCode(transferCode);
        if (!owtrRepository.existsByTransferCodeAndIsActiveTrue(transferCode)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse().message("Owtr not exist"));
        }

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().data(owtrCustomRepository.getDetail(transferCode)));
    }
}
