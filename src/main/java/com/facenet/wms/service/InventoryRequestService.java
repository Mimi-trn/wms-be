package com.facenet.wms.service;

import java.util.stream.Collectors;
import com.facenet.wms.domain.InventoryRequestEntity;
import com.facenet.wms.domain.InventoryRequestItemEntity;
import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import com.facenet.wms.repository.InventoryRequestItemRepository;
import com.facenet.wms.repository.InventoryRequestRepository;
import com.facenet.wms.repository.ItemRepository;
import com.facenet.wms.repository.StockRepository;
import com.facenet.wms.repository.custom.InventoryRequestCustomRepository;
import com.facenet.wms.repository.custom.ItemCustomRepository;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.InventoryRequestDTO;
import com.facenet.wms.service.dto.InventoryRequestItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.InventoryRequestItemMapper;
import com.facenet.wms.service.mapper.InventoryRequestMapper;
import com.facenet.wms.service.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryRequestService {
    private static final Logger logger = LoggerFactory.getLogger(InventoryRequestService.class);

    @Autowired
    InventoryRequestRepository inventoryRequestRepository;
    @Autowired
    InventoryRequestMapper inventoryRequestMapper;
    @Autowired
    DateTimeService dateTimeService;
    @Autowired
    InventoryRequestCustomRepository inventoryRequestCustomRepository;
    @Autowired
    ItemService itemService;
    @Autowired
    StockRepository stockRepository;
    @Autowired
    ItemCustomRepository itemCustomRepository;
    @Autowired
    ItemRepository itemRepository;
    @Autowired
    InventoryRequestItemMapper inventoryRequestItemMapper;
    @Autowired
    InventoryRequestItemRepository inventoryRequestItemRepository;
    //    @Autowired
//    Keycloak keycloak;
    @Autowired
    BusinessLogService businessLogService;

    //    Keycloak keycloak;
    private List<WmsBusinessDetailLogEntity> toDetailLog(InventoryRequestEntity inventoryRequestEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : inventoryRequestEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(inventoryRequestEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(inventoryRequestEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    // tạo yckk
    public CommonResponse createInventoryRequest(InventoryRequestDTO inventoryRequestDTO) {
        InventoryRequestEntity inventoryRequestEntity = inventoryRequestMapper.toEntity(inventoryRequestDTO);
        inventoryRequestEntity.setInventoryRequestCode(
            "YCKK-" +
                dateTimeService.getPoDateFormatter().format(LocalDateTime.now().plusHours(7).toLocalDate()) +
                String.format("-%02d", inventoryRequestRepository.countAllByCreatedAt() + 1)
        );
        //set inventoryRequestCode cho item trong yckk
        for (InventoryRequestItemDTO i : inventoryRequestDTO.getItemList()) {
            i.setInventoryRequestCode(inventoryRequestEntity.getInventoryRequestCode());
        }
        inventoryRequestEntity.setRequesterName(SecurityUtils.getCurrentUserLogin().get());
//        inventoryRequestEntity.setRequesterName(
//            keycloak.realm("facenet").users().search(SecurityUtils.getCurrentUserLogin().get()).get(0).getFirstName() + " " +
//                keycloak.realm("facenet").users().search(SecurityUtils.getCurrentUserLogin().get()).get(0).getLastName());
        inventoryRequestRepository.save(inventoryRequestEntity);
        inventoryRequestItemRepository.saveAll(
            inventoryRequestDTO.getItemList().stream()
                .map(inventoryRequestItemMapper::toEntity)
                .collect(Collectors.toList())
        );
        businessLogService.insertInsertionLog(Constants.FUNCTION.LIST_INVENTORY_FORM, toDetailLog(inventoryRequestEntity));
        return new CommonResponse().success();
    }

    public CommonResponse getAll(PageFilterInput<InventoryRequestDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<InventoryRequestDTO> inventoryRequestDTOPage = inventoryRequestCustomRepository.getAll(input, pageable);
        return new PageResponse().data(inventoryRequestDTOPage.getContent()).dataCount(inventoryRequestDTOPage.getTotalElements()).success();
    }

    public CommonResponse updateInventoryRequest(InventoryRequestDTO inventoryRequestDTO) {
        InventoryRequestEntity inventoryRequestEntity = inventoryRequestRepository.findById(inventoryRequestDTO.getId()).orElse(null);
        if (inventoryRequestEntity == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        InventoryRequestEntity inventoryRequest = inventoryRequestEntity;
        inventoryRequestMapper.updateFromDTO(inventoryRequestEntity, inventoryRequestDTO);
        inventoryRequestRepository.save(inventoryRequestEntity);
        List<Integer> newIdList = new ArrayList<>();
        for (InventoryRequestItemDTO i : inventoryRequestDTO.getItemList()) {
            i.setInventoryRequestCode(inventoryRequestEntity.getInventoryRequestCode());
            if (i.getId() != null) {
                newIdList.add(i.getId());
                InventoryRequestItemEntity item = inventoryRequestItemRepository.findById(i.getId()).orElse(null);
                item.setInventoryRequestCode(i.getInventoryRequestCode());
                item.setAuditQuantity(i.getAuditQuantity());
                item.setRemainQuantity(i.getRemainQuantity());
                item.setItemName(i.getItemName());
                item.setProductCode(i.getProductCode());
                item.setUom(i.getUom());
                inventoryRequestItemRepository.save(item);
            } else {
                InventoryRequestItemEntity item = inventoryRequestItemMapper.toEntity(i);
                inventoryRequestItemRepository.save(item);
                newIdList.add(item.getId());
            }
        }
        //xóa những item ko có trong itemList mới của yckk
        for (Integer id : itemRepository.findAllItemIdByInventoryRequestCode(inventoryRequestDTO.getInventoryRequestCode())) {
            if (!newIdList.contains(id)) {
                ItemEntity item = itemRepository.findById(id).orElse(null);
                if (item != null) {
                    item.setIsActive(false);
                    itemRepository.save(item);
                }
            }
        }
        businessLogService.insertUpdateLog(Constants.FUNCTION.LIST_INVENTORY_FORM, businessLogService.toUpdateLogDetail(inventoryRequest, inventoryRequestEntity));
        return new CommonResponse().success();
    }

    public CommonResponse deleteInventoryRequest(Integer id) {
        InventoryRequestEntity inventoryRequestEntity = inventoryRequestRepository.findById(id).orElse(null);
        inventoryRequestEntity.setIsActive(false);
        inventoryRequestRepository.save(inventoryRequestEntity);
        businessLogService.insertDeleteLog(Constants.FUNCTION.LIST_INVENTORY_FORM, businessLogService.toDeletionLogDetail(inventoryRequestEntity));
        return new CommonResponse<>().success();
    }

    //thay đổi status
    public CommonResponse changeStatus(Integer status, InventoryRequestDTO inventoryRequestDTO) {
        InventoryRequestEntity inventoryRequestEntity = inventoryRequestRepository.findById(inventoryRequestDTO.getId()).orElse(null);
        if (inventoryRequestEntity == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        InventoryRequestEntity inventoryRequest = inventoryRequestEntity;
        inventoryRequestEntity.setContent(inventoryRequestDTO.getContent());
        inventoryRequestEntity.setRecallReason(inventoryRequestDTO.getRecallReason());
        inventoryRequestEntity.setRefusalReason(inventoryRequestDTO.getRefusalReason());
        inventoryRequestEntity.setStatus(status);
        inventoryRequestRepository.save(inventoryRequestEntity);
        businessLogService.insertUpdateLog(Constants.FUNCTION.LIST_INVENTORY_FORM, businessLogService.toUpdateLogDetail(inventoryRequest, inventoryRequestEntity));
        return new CommonResponse<>().success();
    }
}
