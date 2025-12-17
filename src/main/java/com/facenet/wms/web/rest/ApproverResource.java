package com.facenet.wms.web.rest;

import com.facenet.wms.service.ApproverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/approved-by")
public class ApproverResource {

    @Autowired
    ApproverService approverService;

    @GetMapping("")
    public ResponseEntity<?> getApproverList() {
        return approverService.getApproverList();
    }
}
