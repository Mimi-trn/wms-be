package com.facenet.wms.service;

import com.facenet.wms.domain.ConsignmentContractEntity;
import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.ConsignmentContractRepository;
import com.facenet.wms.repository.ItemRepository;
import com.facenet.wms.repository.custom.ConsignmentContractCustomRepositorty;
import com.facenet.wms.repository.custom.ItemCustomRepository;
import com.facenet.wms.service.dto.ConsignmentContractDTO;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ConsignmentContractMapper;
import com.facenet.wms.service.mapper.ItemMapper;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsignmentContractService {
    private static final Logger logger = LoggerFactory.getLogger(ConsignmentContractService.class);

    @Autowired
    ConsignmentContractRepository consignmentContractRepository;

    @Autowired
    ConsignmentContractMapper consignmentContractMapper;

    @Autowired
    ItemRepository itemRepository;

    @Autowired
    ItemService itemService;

    @Autowired
    ConsignmentContractCustomRepositorty consignmentContractCustomRepositorty;

    @Autowired
    ItemMapper itemMapper;

    @Autowired
    ItemCustomRepository itemCustomRepository;

    @Autowired
    DateTimeService dateTimeService;

    @Autowired
    WebSocketService webSocketService;

    @Autowired
    BusinessLogService businessLogService;

    /**
     * Lấy danh sách hợp đồng ký gửi
     * @param input - Filter truyền vào
     * @return
     */
    public CommonResponse getAllContract(PageFilterInput<ConsignmentContractDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<ConsignmentContractDTO> consignmentContractDTOS = consignmentContractCustomRepositorty.getAll(input, pageable);

        return new PageResponse<List<ConsignmentContractDTO>>(consignmentContractDTOS.getTotalElements())
            .success()
            .data(consignmentContractDTOS.getContent());
    }

    //TODO DONE
    /**
     * Thêm mới hợp đồng ký gửi
     * @param consignmentContractDTO - Thông tin hợp đồng cùng với danh sách hàng hóa
     * @return thông báo thêm mới hợp đồng thành công
     */
    @Transactional
    public CommonResponse createContract(ConsignmentContractDTO consignmentContractDTO) throws JsonProcessingException {
        ConsignmentContractEntity consignmentContractEntity = new ConsignmentContractEntity();
        if (
            !consignmentContractDTO.getConsignmentContractCode().isEmpty() &&
            !consignmentContractRepository.existsAllByConsignmentContractCodeAndIsActive(
                consignmentContractDTO.getConsignmentContractCode(),
                true
            )
        ) {
            consignmentContractEntity = consignmentContractMapper.toEntity(consignmentContractDTO);
        } else if (consignmentContractDTO.getConsignmentContractCode().isEmpty()) {
            consignmentContractEntity = consignmentContractMapper.toEntity(consignmentContractDTO);
            consignmentContractEntity.setConsignmentContractCode(
                "HDKG-" +
                dateTimeService.getPoDateFormatter().format(LocalDate.now()) +
                String.format("-%02d", consignmentContractRepository.countAllByCreatedAt() + 1)
            );
        } else {
            throw new CustomException(HttpStatus.CONFLICT, "duplicate", consignmentContractDTO.getConsignmentContractCode());
        }
        consignmentContractEntity.setIqcCreated(false);
        consignmentContractRepository.save(consignmentContractEntity);
        for (ItemDTO itemDTO : consignmentContractDTO.getItemList()){
            itemDTO.setConsignmentContractCode(consignmentContractEntity.getConsignmentContractCode());
            itemDTO.setRequestQuantity(itemDTO.getQuantityInContract());
        }
        itemRepository.saveAll(itemMapper.toEntity(consignmentContractDTO.getItemList()));
        //TODO nếu không phải bản nháp, bắn thông báo
        if (consignmentContractEntity.getStatus().equals(Constants.CONSIGNMENT_CONTRACT.STATUS_OPEN)) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_CONSIGNMENT_CONTRACT_CREATE, consignmentContractEntity.getConsignmentContractCode());
        }
        return new CommonResponse<>().success(Message.CONSIGNMENT_CONTRACT.CREATE_SUCCESS);
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(ConsignmentContractEntity consignmentContractEntity){
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : consignmentContractEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(consignmentContractEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(consignmentContractEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }


    /**
     * Cập nhật hợp đồng ký gửi
     * @param consignmentContractDTO - Thông tin hdkg mới
     * @param consignmentContractCode - Mã hợp đồng ký gửi cần cập nhật
     * @return thông báo cập nhật thành công
     */
    public CommonResponse updateContract(ConsignmentContractDTO consignmentContractDTO, String consignmentContractCode) throws JsonProcessingException {
        ConsignmentContractEntity consignmentContractEntity = consignmentContractRepository.findByConsignmentContractCodeAndIsActive(
            consignmentContractCode,
            true
        );
        if (consignmentContractEntity == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        consignmentContractMapper.updateFromDTO(consignmentContractEntity, consignmentContractDTO);
        consignmentContractRepository.save(consignmentContractEntity);
        for (ItemDTO itemDTO : consignmentContractDTO.getItemList()){
            if (itemDTO.getId() != null) {
                ItemEntity item = itemRepository.findById(itemDTO.getId()).orElse(null);
                if (item != null){
                    itemMapper.updateFromDTO(item, itemDTO);
                    itemDTO.setRequestQuantity(itemDTO.getQuantityInContract());
                    itemRepository.save(item);
                }
            } else {
                itemDTO.setConsignmentContractCode(consignmentContractEntity.getConsignmentContractCode());
                itemRepository.save(itemMapper.toEntity(itemDTO));
            }
        }
        //TODO nếu không phải bản nháp, bắn thông báo
        if (consignmentContractEntity.getStatus().equals(Constants.CONSIGNMENT_CONTRACT.STATUS_OPEN)) {
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_CONSIGNMENT_CONTRACT_CREATE, consignmentContractEntity.getConsignmentContractCode());
        }
        return new CommonResponse().success(Message.CONSIGNMENT_CONTRACT.UPDATE_SUCCESS);
    }

    public CommonResponse removeItemFromContract(String consignmentContractCode, List<String> itemCode) {
        if (!consignmentContractRepository.existsAllByConsignmentContractCodeAndIsActive(consignmentContractCode, true)) {
            throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        }
        for (String i : itemCode) {
            ItemEntity item = itemRepository.findByProductCodeAndConsignmentContractCodeAndIsActive(i, consignmentContractCode, true);
            if (item != null) {
                item.setIsActive(false);
                itemRepository.save(item);
            }
        }
        return new CommonResponse<>().success();
    }

    public CommonResponse getItemListOfContract(PageFilterInput<ItemDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<ItemEntity> itemEntities = itemCustomRepository.findItemForContract(input, pageable);
        List<ItemDTO> dtoList = new ArrayList<>();
        for (ItemEntity l : itemEntities.getContent()) {
            dtoList.add(itemMapper.toDto(l));
        }
        return new PageResponse<List<ItemDTO>>(itemEntities.getTotalElements()).success().data(dtoList);
    }

    public CommonResponse deleteContract(String consignmentContractCode) {
        ConsignmentContractEntity consignmentContractEntity = consignmentContractRepository.findByConsignmentContractCodeAndIsActive(
            consignmentContractCode,
            true
        );
        if (consignmentContractEntity == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        consignmentContractEntity.setIsActive(false);
        consignmentContractRepository.save(consignmentContractEntity);
        return new CommonResponse().success();
    }
}
