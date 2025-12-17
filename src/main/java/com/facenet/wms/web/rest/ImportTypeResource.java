package com.facenet.wms.web.rest;

import com.facenet.wms.service.ImportTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/import-type")
public class ImportTypeResource {

    @Autowired
    private ImportTypeService importTypeService;

    @GetMapping("")
    public ResponseEntity<?> getAllImportType() {
        return importTypeService.getImportType();
    }
}
