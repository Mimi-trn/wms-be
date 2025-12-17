package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.BomBodyCardMaterialsEntity;
import com.facenet.wms.domain.ProductionRequirementItemsEntity;
import com.facenet.wms.service.dto.BomBodyCardMaterialDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BomBodyCardMaterialCustomRepository {
    Page<BomBodyCardMaterialsEntity> getAll(PageFilterInput<BomBodyCardMaterialDTO> input, Pageable pageable);
    Page<BomBodyCardMaterialDTO> getByTechFormCodeAndMaterialCode(Integer techFormId, String materialCode);
    Page<ProductionRequirementItemsEntity> getProductionRequirementItemsEntity(PageFilterInput<BomBodyCardMaterialDTO> input, Pageable pageable);
}
