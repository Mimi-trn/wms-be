package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.Citt1CustomRepository;
import com.facenet.wms.repository.custom.CoittCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PurchaseOrderItemService {

    private final Logger log = LoggerFactory.getLogger(PurchaseOrderItemService.class);

    @Autowired
    private PurchaseOrderItemRepository itemRepository;

    @Autowired
    private CoittCustomRepository coittCustomRepository;

    @Autowired
    private Citt1CustomRepository citt1CustomRepository;

    @Autowired
    private CoittEntityMapper coittEntityMapper;

    @Autowired
    private Citt1EntityMapper citt1EntityMapper;

    @Autowired
    private PurchaseOrderItemMapper itemMapper;

    private List<CoittDTO> paginate(List<CoittDTO> items, int page, int pageSize) {
        int fromIndex = page * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        return items.subList(fromIndex, toIndex);
    }

    public PageResponse<List<CoittDTO>> getAllItems(PageFilterInput2<CoittDTO> input) {
        int page = input.getPageNumber();
        int pageSize = input.getPageSize();

        Pageable pageable = Pageable.unpaged();

        input.getFilter().setItemGroupCode(102);
        Page<CoittEntity> coittEntities = coittCustomRepository.getAll(input, pageable);
        Page<Citt1Entity> citt1Entities = citt1CustomRepository.getAll(input, pageable);
        List<CoittEntity> listCoitt = coittEntities.getContent();

        List<CoittDTO> resultList = new ArrayList<>();
        for (CoittEntity coittEntity : listCoitt) {
            resultList.add(coittEntityMapper.toDto(coittEntity));
        }
        if (input.getPageSize() == 0 || pageSize * (page + 1) > resultList.size()) {
            List<Citt1Entity> listCitt1 = citt1Entities.getContent();
            for (Citt1Entity citt1Entity : listCitt1) {
                resultList.add(citt1EntityMapper.toDto(citt1Entity));
            }
        }
        if (input.getPageSize() != 0) {
            resultList = paginate(resultList, page, pageSize);
        }

        return new PageResponse<List<CoittDTO>>().data(resultList).dataCount(listCoitt.size() + citt1Entities.getContent().size()).success();
    }

    public void deleteItemsByPoNotInList(String poCode, List<PurchaseOrderItemDTO> itemList) {
        List<PurchaseOrderItemEntity> itemEntityList = itemRepository.findAllByPoCodeAndIsActiveTrue(poCode);
        if (itemEntityList == null) {
            log.trace("No item to delete for update po function");
        } else {
            for (PurchaseOrderItemEntity item : itemEntityList) {
                if (itemList.stream().noneMatch(p -> p.getId().equals(item.getId()))) {
                    item.setIsActive(false);
                }
            }
            itemRepository.saveAll(itemEntityList);
            log.trace("delete items success");
        }
    }

    public ResponseEntity<?> getListItemsByPoCode(String poCode) {
        List<PurchaseOrderItemEntity> listItems = itemRepository.findAllByPoCodeAndIsActiveTrue(poCode);
        if (listItems.size() == 0) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new CommonResponse<>().isOk(false).message("Invalid purchase order code"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Get list items successfully").data(listItems));
    }

    public ResponseEntity<?> getQcPassedItemList(String poCode) {
        List<PurchaseOrderItemEntity> itemEntityList = itemRepository.findAllByPoCodeAndStatusAndIsActiveTrue(poCode, 2);
        if (itemEntityList.size() == 0) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().isOk(false).message("the item list is null"));
        }
        List<PurchaseOrderItemDTO> list = itemMapper.toDto(itemEntityList);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().isOk(true).data(list));
    }
}
