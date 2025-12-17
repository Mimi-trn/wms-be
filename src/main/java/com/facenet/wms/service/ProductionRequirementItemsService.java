package com.facenet.wms.service;

import com.facenet.wms.repository.ItemExportRepository;
import com.facenet.wms.repository.ProductionRequirementItemsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



@Service
public class ProductionRequirementItemsService {

    private static final Logger logger = LoggerFactory.getLogger(ProductionRequirementItemsService.class);

    @Autowired
    private ProductionRequirementItemsRepository productionRequirementItemsRepository;

    @Autowired
    private ItemExportRepository itemExportRepository;

//    public void updateProductionItemsAfterApproveGdn(ItemExportEntity itemExportEntity) {
//        ProductionRequirementItemsEntity productionRequirementItemEntity = productionRequirementItemsRepository
//            .findByMaterialCodeAndTechFormCode(
//                itemExportEntity.getProductCode(), itemExportEntity.getWoCode()
//            );
//        productionRequirementItemEntity
//            .setQuantityHold(
//                productionRequirementItemEntity.getQuantityHold() - itemExportEntity.getActualQuantity() - itemExportEntity.getRequestQuantity()
//            );
//        productionRequirementItemsRepository.save(productionRequirementItemEntity);
//    }
}
