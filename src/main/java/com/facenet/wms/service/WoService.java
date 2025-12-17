package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.WorkOrderStatus;
import com.facenet.wms.repository.ProductionRequirementItemsRepository;
import com.facenet.wms.repository.TechFormRepository;
import com.facenet.wms.repository.WorkOrderItemRepository;
import com.facenet.wms.repository.WorkOrderRepository;
import com.facenet.wms.repository.custom.BomBodyCardMaterialCustomRepository;
import com.facenet.wms.repository.custom.ProductionRequirementCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class WoService {
    private static final Logger logger = LoggerFactory.getLogger(WoService.class);

    @Autowired
    private BomBodyCardMaterialCustomRepository bomBodyCardMaterialCustomRepository;

    @Autowired
    private ProductionRequirementCustomRepository productionRequirementCustomRepository;

    @Autowired
    private TechFormRepository techFormRepository;

    @Autowired
    private ProductionRequirementItemsRepository productionRequirementItemsRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Autowired
    private WorkOrderItemRepository workOrderItemRepository;

    public ResponseEntity<?> getAllWo(PageFilterInput2<ApsWorkOrderDto> input){

        QWorkOrderEntity qWorkOrderEntity = QWorkOrderEntity.workOrderEntity;
        JPAQuery<ItemGroupDTO> query = new JPAQuery<>(entityManager);
        query.select(
            new QWorkOrderDTO(
                qWorkOrderEntity.id,
                qWorkOrderEntity.woCode,
                qWorkOrderEntity.productCode,
                qWorkOrderEntity.productName,
                qWorkOrderEntity.uom,
                qWorkOrderEntity.startDate,
                qWorkOrderEntity.endDate,
                qWorkOrderEntity.status
        ))
            .from(qWorkOrderEntity);

        BooleanBuilder booleanBuilder = new BooleanBuilder();

        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageNumber(), input.getPageSize());
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        query.where(booleanBuilder).orderBy(qWorkOrderEntity.id.desc());

        Page result = new PageImpl(query.fetch(), pageable, query.fetchCount());

        return ResponseEntity
            .ok()
            .body(
                new CommonResponse<>().errorCode("00").message("SC").isOk(true).data(result)
            );
    }
    public CommonResponse getAllProductionRequirement(PageFilterInput<ProductionRequirementsDTO> input){
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<ProductionRequirementsEntity> productionRequirementsDTOS = productionRequirementCustomRepository.getAll(input, pageable);
        return new PageResponse<List<ProductionRequirementsEntity>>(productionRequirementsDTOS.getTotalElements())
            .success()
            .data(productionRequirementsDTOS.getContent());
    }

    public CommonResponse getAllBomBodyCardMaterial(PageFilterInput<BomBodyCardMaterialDTO> input){
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<ProductionRequirementItemsEntity> bomBodyCardMaterialsEntities = bomBodyCardMaterialCustomRepository.getProductionRequirementItemsEntity(input, pageable);
        return new PageResponse<List<ProductionRequirementItemsEntity>>(bomBodyCardMaterialsEntities.getTotalElements())
            .success()
            .data(bomBodyCardMaterialsEntities.getContent());
    }

    public void updateWhStatusOfTechForm(String techFormCode){
        TechFormsEntity techFormsEntity = techFormRepository.findByTechFormCodeAndIsActiveTrue(techFormCode);
        List<ProductionRequirementItemsEntity> productionRequirementItemsEntities = productionRequirementItemsRepository.findAllByTechFormCode(techFormCode);
        Boolean isClose = true;
        for (ProductionRequirementItemsEntity p : productionRequirementItemsEntities){
            if ( p.getQuantityHold() == null || p.getQuantityHold() > 0.0 ){
                isClose = false;
            }
        }
        if (isClose) {
            techFormsEntity.setWhStatus(0);
            techFormRepository.save(techFormsEntity);
        }
    }

    @Transactional
    public ResponseEntity<?> createWorkOrder(WorkOrderDTO dto) {

        WorkOrderEntity workOrder = new WorkOrderEntity();
        String newWoCode = "WO-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        workOrder.setWoCode(newWoCode);
        workOrder.setProductCode(dto.getProductCode());
        workOrder.setProductName(dto.getProductName());
        workOrder.setUom(dto.getUom());
        workOrder.setStartDate(dto.getStartDate());
        workOrder.setEndDate(dto.getEndDate());
        workOrder.setStatus(WorkOrderStatus.WAIT_MATERIALS.getValue());
        workOrderRepository.save(workOrder);

        for (WorkOrderItemDTO workOrderItemDTO : dto.getWorkOrderItemList()) {
            WorkOrderItemEntity workOrderItem = new WorkOrderItemEntity();
            workOrderItem.setWoCode(newWoCode);
            workOrderItem.setItemCode(workOrderItemDTO.getItemCode());
            workOrderItem.setItemName(workOrderItemDTO.getItemName());
            workOrderItem.setUom(workOrderItemDTO.getUom());
            workOrderItem.setRequestQuantity(workOrderItemDTO.getRequestQuantity());
            workOrderItemRepository.save(workOrderItem);
        }

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }
}
