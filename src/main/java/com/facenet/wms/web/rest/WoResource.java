package com.facenet.wms.web.rest;

import com.facenet.wms.service.WoService;
import com.facenet.wms.service.dto.ApsWorkOrderDto;
import com.facenet.wms.service.dto.WorkOrderDTO;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "api/wo")
public class WoResource {
    @Autowired
    WoService woService;

    @PostMapping("/create")
    public ResponseEntity<?> createWorkOrder(@RequestBody WorkOrderDTO dto) {
        return woService.createWorkOrder(dto);
    }

    @PostMapping("")
    public ResponseEntity<?> getWorkOrder(@RequestBody PageFilterInput2<ApsWorkOrderDto> input){
        return woService.getAllWo(input);
    }

}
