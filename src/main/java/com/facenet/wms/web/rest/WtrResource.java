package com.facenet.wms.web.rest;

import com.facenet.wms.service.LocationItemTransferService;
import com.facenet.wms.service.WtrService;
import com.facenet.wms.service.dto.WtrFilterDTO;
import com.facenet.wms.service.dto.WtrNewDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/wtr")
@RequiredArgsConstructor
public class WtrResource {

    private final WtrService wtrService;
    private final LocationItemTransferService locationItemTransferService;

    @PostMapping("/all")
    public ResponseEntity<CommonResponse> getAll(@RequestBody PageFilterInput<WtrFilterDTO> input) {
        return wtrService.getAll(input);
    }

    /**
     * Tạo phiếu chuyển kho
     */
    @PostMapping("/add")
    public CommonResponse<?> transferStock(@RequestBody WtrNewDTO input) {
        return wtrService.createWtr(input);
    }

    /**
     * Lấy chi tiết phiếu chuyển kho
     */
    @GetMapping("/detail")
    public ResponseEntity<CommonResponse> getWtrDetail(@RequestParam String wtrCode) {
        return wtrService.getWtrDetail(wtrCode);
    }
}
