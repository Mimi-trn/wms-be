package com.facenet.wms.web.rest;

import com.facenet.wms.service.APSService;
import com.facenet.wms.service.dto.ApsSellOrderDTO;
import com.facenet.wms.service.dto.ApsSellOrderProductDto;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sell-order")
public class SellOrderResource {
    @Autowired
    APSService apsService;

    @PostMapping("")
    public CommonResponse getSellOrder(@RequestBody PageFilterInput2<ApsSellOrderDTO> input) {
        PageResponse<List<ApsSellOrderDTO>> response = apsService.callApiApsSellOrder(input).getBody();
        return new PageResponse<List<ApsSellOrderDTO>>().success().data(response.getData()).dataCount(response.getDataCount());
    }
    @PostMapping("/list-order-product")
    public CommonResponse getProductInSellOrder(@RequestBody PageFilterInput2<ApsSellOrderProductDto> input) {
        CommonResponse<?> response = apsService.callApiApsSellOrderProduct(input).getBody();
        return response;
    }
}
