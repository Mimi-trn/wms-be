package com.facenet.wms.service;

import com.facenet.wms.domain.ImportTypeEntity;
import com.facenet.wms.repository.ImportTypeRepository;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ImportTypeService {

    @Autowired
    private ImportTypeRepository importTypeRepository;

    public ResponseEntity<?> getImportType() {
        List<ImportTypeEntity> importTypeEntityList;
        importTypeEntityList = importTypeRepository.findAll();
        if (importTypeEntityList.size() == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new CommonResponse<>().isOk(false).message("Don't have any import type"));
        }
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get all import type successfully").data(importTypeEntityList));
    }
}
