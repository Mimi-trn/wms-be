package com.facenet.wms.web.rest;

import com.facenet.wms.service.ParamService;
import com.facenet.wms.service.dto.ParamDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/param")
public class ParamResource {

    @Autowired
    private ParamService paramService;

    @GetMapping("")
    public ResponseEntity<?> getListParam(@RequestParam("param_code") String paramCode) {
        return paramService.getListParamByCode(paramCode);
    }

    @PostMapping("")
    public ResponseEntity<?> createOrUpdateParam(@RequestBody ParamDTO paramDTO) {
        return paramService.createOrUpdateParam(paramDTO);
    }
}
