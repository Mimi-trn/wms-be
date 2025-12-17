package com.facenet.wms.service;

import com.facenet.wms.domain.ApproverEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.mapper.ApproverMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional
public class ApproverService {

    private final Logger log = LoggerFactory.getLogger(ApproverService.class);

    @Autowired
    private ApproverRepository approverRepository;

    @Autowired
    private ApproverMapper approverMapper;

    public ResponseEntity<?> getApproverList() {
        List<ApproverEntity> approverEntities = approverRepository.findAllByIsActiveIsTrue();
        if (approverEntities.size() == 0) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>()
                    .result("404", "Approver List not exist", false));
        }
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(approverMapper.toDto(approverEntities)));
    }
}
