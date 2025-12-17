package com.facenet.wms.web.rest;

import com.facenet.wms.service.ProductOrderService;
import com.facenet.wms.service.dto.ProductOrderDTO;
import com.facenet.wms.service.dto.ProductOrderDetailDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/product-order")
public class ProductOrderResource {
    @Autowired
    ProductOrderService productOrderService;

    @PostMapping("/")
    public CommonResponse getAllSo(@RequestBody PageFilterInput<ProductOrderDTO> input){
        return productOrderService.getAllPO(input);
    }

    @PostMapping("/item-list")
    public CommonResponse getAllItemList(@RequestBody PageFilterInput<ProductOrderDetailDTO> input){
        return productOrderService.getPoDetail(input);
    }
}
