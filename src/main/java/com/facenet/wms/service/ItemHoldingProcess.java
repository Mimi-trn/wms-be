package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.BomBodyCardMaterialCustomRepository;
import com.facenet.wms.service.dto.BomBodyCardMaterialDTO;
import com.facenet.wms.service.mapper.ProductionRequirementItemMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@EnableAsync
public class ItemHoldingProcess {
    private static final Logger logger = LoggerFactory.getLogger(ItemHoldingProcess.class);

    @Autowired
    BomBodyCardMaterialCustomRepository bomBodyCardMaterialCustomRepository;
    @Autowired
    BomBodyCardMaterialRepository bomBodyCardMaterialRepository;
    @Autowired
    StockRepository stockRepository;
    @Autowired
    ProductionRequirementItemsRepository productionRequirementItemsRepository;
    @Autowired
    ProductionRequirementItemMapper productionRequirementItemMapper;
    @Autowired
    TechFormRepository techFormRepository;
    @Autowired
    ProductOrderDetailRepository productOrderDetailRepository;

//    @Async
//    @Scheduled(fixedDelay = 10 * 1000)
    public void holdItemForTechForm(){
        List<ProductionRequirementItemsEntity> list = productionRequirementItemsRepository.findAllByIsHolded(false);
        for (ProductionRequirementItemsEntity b : list){
            StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(b.getMaterialCode(), "K0013");
            if (stockEntity != null) {
                stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() + b.getQuantity());
                stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - b.getQuantity());
                b.setQuantityHold(b.getQuantity());
                b.setIsHolded(true);
                stockRepository.save(stockEntity);
                productionRequirementItemsRepository.save(b);
            }
        }
    }
//    @Async
//    @Scheduled(fixedDelay = 60 * 1000)
    public void cloneAndMergeItem(){
        List<BomBodyCardMaterialsEntity> bomBodyCardMaterialsEntities = bomBodyCardMaterialRepository.findAll();
        for (BomBodyCardMaterialsEntity bomBodyCardMaterials : bomBodyCardMaterialsEntities){
            if ( bomBodyCardMaterialRepository.getTechFormIdOfMaterial(bomBodyCardMaterials.getId()) != null ){
                Page<BomBodyCardMaterialDTO> bomBodyCardMaterialDTOS = bomBodyCardMaterialCustomRepository
                    .getByTechFormCodeAndMaterialCode(bomBodyCardMaterialRepository.getTechFormIdOfMaterial(bomBodyCardMaterials.getId()), bomBodyCardMaterials.getMaterialCode());
                if (!productionRequirementItemsRepository.existsByTechFormIdAndMaterialCodeIgnoreCase(bomBodyCardMaterialRepository.getTechFormIdOfMaterial(bomBodyCardMaterials.getId()), bomBodyCardMaterials.getMaterialCode())) {
                    ProductionRequirementItemsEntity productionRequirementItemsEntities = productionRequirementItemMapper.toEntity(bomBodyCardMaterialDTOS.getContent().get(0));
                    productionRequirementItemsEntities.setIsHolded(false);
                    productionRequirementItemsRepository.save(productionRequirementItemsEntities);
                }
            }
        }
    }
//    @Async
//    @Scheduled(fixedDelay = 10 * 1000)
    public void holdItemForProductOrder(){
        List<ProductOrderDetailEntity> productOrderDetailEntities = productOrderDetailRepository.findAllByIsActiveTrueAndIsHoldedFalse();
        for (ProductOrderDetailEntity p : productOrderDetailEntities) {
            StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(p.getProductCode(), "K0013");
            if (stockEntity != null) {
                stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() + p.getQuantity());
                stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - p.getQuantity());
                p.setHoldQuantity(p.getQuantity());
                p.setIsHolded(true);
                stockRepository.save(stockEntity);
                productOrderDetailRepository.save(p);
            }
        }
    }
}
