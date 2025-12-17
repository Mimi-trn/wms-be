package com.facenet.wms.service;

import com.facenet.wms.domain.ProductOrderDetailEntity;
import com.facenet.wms.domain.ProductOrdersEntity;
import com.facenet.wms.repository.ProductOrderDetailRepository;
import com.facenet.wms.repository.ProductOrderRepository;
import com.facenet.wms.repository.custom.ProductOrderCustomRepository;
import com.facenet.wms.service.dto.ProductOrderDTO;
import com.facenet.wms.service.dto.ProductOrderDetailDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductOrderService {

    @Autowired
    private ProductOrderCustomRepository productOrderCustomRepository;

    @Autowired
    private ProductOrderRepository productOrderRepository;

    @Autowired
    private ProductOrderDetailRepository productOrderDetailRepository;

    public CommonResponse getAllPO(PageFilterInput<ProductOrderDTO> input){
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<ProductOrderDTO> productOrderDTOS = productOrderCustomRepository.getAllPO(input, pageable);
        return new PageResponse<List<ProductOrderDTO>>(productOrderDTOS.getTotalElements())
            .success()
            .data(productOrderDTOS.getContent());
    }
    public CommonResponse getPoDetail(PageFilterInput<ProductOrderDetailDTO> input){
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<ProductOrderDetailDTO> productOrderDetailDTOS = productOrderCustomRepository.getPODetail(input, pageable);
        return new PageResponse<List<ProductOrderDetailDTO>>(productOrderDetailDTOS.getTotalElements())
            .success()
            .data(productOrderDetailDTOS.getContent());

    }

    public void updateWhStatusOfProductOrder(String productOrderCode){
        ProductOrdersEntity productOrdersEntity = productOrderRepository.findByProductOrderCodeAndIsActiveTrue(productOrderCode);
        List<ProductOrderDetailEntity> productOrderDetailEntities = productOrderDetailRepository.findAllByProductOrderCodeAndIsActiveTrue(productOrderCode);
        Boolean isClose = true;
        for (ProductOrderDetailEntity p : productOrderDetailEntities){
            if ( p.getHoldQuantity() == null || p.getHoldQuantity() > 0.0 ){
                isClose = false;
            }
        }
        if (isClose) {
            productOrdersEntity.setWhStatus(0);
            productOrderRepository.save(productOrdersEntity);
        }
    }

}
