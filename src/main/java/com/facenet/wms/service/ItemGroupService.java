package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.ItemGroupDTO;
import com.facenet.wms.service.dto.QItemGroupDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ItemGroupService {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ItemGroupRepository itemGroupRepository;

    @Autowired
    private StockLocationRepository stockLocationRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private WarningRepository warningRepository;

    public ResponseEntity<CommonResponse> getItemGroupList(PageFilterInput<ItemGroupDTO> input) {
        QItemGroupEntity qItemGroupEntity = QItemGroupEntity.itemGroupEntity;
        JPAQuery<ItemGroupDTO> query = new JPAQuery<>(entityManager);
        query
            .select(
                new QItemGroupDTO(
                    qItemGroupEntity.id.min(),
                    qItemGroupEntity.itemGroupId,
                    qItemGroupEntity.itemGroupName.min(),
                    qItemGroupEntity.unit.min()
                )
            )
            .from(qItemGroupEntity)
            .groupBy(qItemGroupEntity.itemGroupId)
        ;

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qItemGroupEntity.isActive.isTrue());

        ItemGroupDTO filter = input.getFilter();

        if (filter.getItemGroupId() != null) {
            booleanBuilder.and(qItemGroupEntity.itemGroupId.eq(filter.getItemGroupId()));
        }
        if (filter.getItemGroupName() != null) {
            booleanBuilder.and(qItemGroupEntity.itemGroupName.containsIgnoreCase(filter.getItemGroupName().trim()));
        }

        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }

        query.where(booleanBuilder);

        Page result = new PageImpl(query.fetch(), pageable, query.fetchCount());
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().isOk(true).message("Thành công").data(result));
    }

    public ResponseEntity<CommonResponse> getItemList(PageFilterInput<ItemGroupDTO> input) {
        QItemGroupEntity qItemGroupEntity = QItemGroupEntity.itemGroupEntity;
        JPAQuery<ItemGroupDTO> query = new JPAQuery<>(entityManager);
        query
            .select(
                new QItemGroupDTO(
                    qItemGroupEntity.id,
                    qItemGroupEntity.itemCode,
                    qItemGroupEntity.itemName,
                    qItemGroupEntity.unit
                )
            )
            .from(qItemGroupEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qItemGroupEntity.isActive.isTrue());

        // Tìm kiếm common
        String common = input.getCommon().trim();
        if(input.getCommon() != null ) {
            booleanBuilder.and(
                qItemGroupEntity.itemCode.containsIgnoreCase(common)
                    .or(qItemGroupEntity.itemName.containsIgnoreCase(common))
            );
        }

        // Tìm kiếm filter
        ItemGroupDTO filter = input.getFilter();
        if(filter.getItemCode() != null) {
            booleanBuilder.and(qItemGroupEntity.itemCode.containsIgnoreCase(filter.getItemCode().trim()));
        }
        if(filter.getItemName() != null) {
            booleanBuilder.and(qItemGroupEntity.itemName.containsIgnoreCase(filter.getItemName().trim()));
        }
        if(filter.getItemGroupName() != null ) {
            booleanBuilder.and(qItemGroupEntity.itemGroupName.containsIgnoreCase(filter.getItemGroupName().trim()));
        }

        Pageable pageable = input.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(input.getPageIndex(), input.getPageSize());

        query.where(booleanBuilder).offset(pageable.getOffset()).limit(pageable.getPageSize());

        Page result = new PageImpl(query.fetch(), pageable, query.fetchCount());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().errorCode("00").isOk(true).message("Thành công").data(result));
    }

    @Transactional
    public ResponseEntity<?> create(ItemGroupDTO input) {
        ItemGroupEntity itemGroupEntity = new ItemGroupEntity();

        String newItemCode = UUID.randomUUID().toString().substring(0,6);
        itemGroupEntity.setItemCode(newItemCode);
        itemGroupEntity.setUnit(input.getUnit());
        itemGroupEntity.setItemName(input.getItemName());
        itemGroupEntity.setItemGroupName(input.getItemGroupName());
        itemGroupEntity.setDescription(input.getDescription());
        itemGroupEntity.setIsActive(true);
        switch (input.getItemGroupName()) {
            case "TP" -> itemGroupEntity.setItemGroupId(1);
            case "NVL" -> itemGroupEntity.setItemGroupId(2);
            case "CCDC" -> itemGroupEntity.setItemGroupId(3);
            default -> itemGroupEntity.setItemGroupId(0);
        }


        itemGroupRepository.save(itemGroupEntity);

        // TODO: tạo tồn = 0 với tất cả các vị trí
        List<WarehouseEntity> warehouseList = warehouseRepository.findAll();

        for (WarehouseEntity warehouse : warehouseList ) {
            List<LocationEntity> locationList = locationRepository.findByWarehouseCode(warehouse.getWarehouseCode());
            for (LocationEntity location : locationList) {
                StockLocationEntity stockLocation = new StockLocationEntity();
                stockLocation.setLocationCode(location.getLocationCode());
                stockLocation.setItemCode(newItemCode);
                stockLocation.setItemName(input.getItemName());
                stockLocation.setLocationName(location.getLocationName());
                stockLocation.setWarehouseCode(warehouse.getWarehouseCode());
                stockLocation.setStockLocationQuantity(0.0);
                stockLocation.setItemGroup(input.getItemGroupName());
                stockLocation.setUom(input.getUnit());
                stockLocation.setDescription(input.getDescription());
                stockLocation.setIsActive(true);
                stockLocationRepository.save(stockLocation);
            }
        }

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }

    @Scheduled(cron = "0 15 9 * * ?")
    public ResponseEntity<?> warning() {

        List<ItemGroupEntity> itemGroupEntityList = itemGroupRepository.findAllByItemCode();
        for (ItemGroupEntity itemGroupEntity : itemGroupEntityList) {
            List<StockLocationEntity> stockLocationEntityList = stockLocationRepository.findAllByItemCode(itemGroupEntity.getItemCode());
            double totalStock = 0.0;

            for (StockLocationEntity stock : stockLocationEntityList) {
                totalStock += stock.getStockLocationQuantity();
            }

            if (totalStock < 100.0) {
                // Tạo cảnh báo
                WarningEntity warningEntity = new WarningEntity();
                warningEntity.setWarningCode(UUID.randomUUID().toString().substring(0,6));
                warningEntity.setContent(itemGroupEntity.getItemName() + " có số lượng tồn kho dưới mức tồn kho an toàn");
                warningEntity.setWarningType(2);
                warningEntity.setIsRead(false);
                warningEntity.setCreateAt(Instant.now());
                warningEntity.setStatus(1);
                warningRepository.save(warningEntity);
            }

        }

        return null;
    }

}
