package com.facenet.wms.service;

import com.facenet.wms.repository.ItemExportRepository;
import com.facenet.wms.repository.ProductOrderDetailRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class ProductOrderDetailService {

    private static final Logger logger = LoggerFactory.getLogger(ProductOrderDetailService.class);

    @Autowired
    private ProductOrderDetailRepository productOrderDetailRepository;

    @Autowired
    private ItemExportRepository itemExportRepository;

//    public void updateProductOrderItemsAfterApproveGdn(ItemExportEntity itemExportEntity) {
//        ProductOrderDetailEntity productOrderDetailEntity = productOrderDetailRepository
//            .findByProductCodeAndProductOrderCodeAndIsActiveIsTrue(
//                itemExportEntity.getProductCode(), itemExportEntity.getSoCode()
//            );
//        productOrderDetailEntity
//            .setHoldQuantity(
//                productOrderDetailEntity.getHoldQuantity() - itemExportEntity.getActualQuantity() - itemExportEntity.getRequestQuantity()
//            );
//        productOrderDetailRepository.save(productOrderDetailEntity);
//    }
}
