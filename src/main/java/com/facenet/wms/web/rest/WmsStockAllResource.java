package com.facenet.wms.web.rest;

import com.facenet.wms.repository.WmsStockAllRepository;
import com.facenet.wms.service.WmsStockAllService;
import com.facenet.wms.service.dto.WmsStockAllDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;


@RequestMapping("/api/stock")
@RestController
public class WmsStockAllResource {

    @Autowired
    private WmsStockAllService wmsStockAllService;

    @Autowired
    private WmsStockAllRepository wmsStockAllRepository;

    @PostMapping("/all")
    public CommonResponse<Page<WmsStockAllDTO>> getAll(@RequestBody PageFilterInput<WmsStockAllDTO> input) {
        return wmsStockAllService.getAll(input);
    }

    @GetMapping("/export")
    public ResponseEntity<ByteArrayResource> export() throws IOException {
        byte[] data = wmsStockAllService.exportStockToExcel();
        ByteArrayResource resource = new ByteArrayResource(data);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=stock.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .contentLength(data.length)
            .body(resource);
    }

}

