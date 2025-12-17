package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.WtrCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.mapper.WtrMapper;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WtrService {

    private final WtrRepository wtrRepository;

    private final WtrCustomRepository wtrCustomRepository;

    @Autowired
    private StockLocationRepository stockLocationRepository;

    @Autowired
    private TransferRequestRepository transferRequestRepository;

    @Autowired
    private LocationItemTransferRepository locationItemTransferRepository;

    @Autowired
    private WtrMapper wtrMapper;

    @Autowired
    private ItemTransferRepository itemTransferRepository;

    @Autowired
    private MailService mailService;

    @Autowired
    private EmailConfigurationRepository emailConfigurationRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ItemGroupRepository itemGroupRepository;

    @Autowired
    private StockReportEntityRepository stockReportEntityRepository;

    public ResponseEntity<CommonResponse> getAll(PageFilterInput<WtrFilterDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<WtrDTO> result = wtrCustomRepository.getAll(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<WtrDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    /**
     * Tạo phiếu chuyển kho
     */
    @Transactional
    public CommonResponse<?> createWtr(WtrNewDTO input) {

        // Lấy thông tin chung từ ycck
        WTREntity wtrEntity = wtrMapper.toEntity(input.getWtrDTO());
        wtrEntity.setWtrCode(
            "PC-FCIM-" + String.format("%07d", wtrRepository.count() > 0 ? wtrRepository.findTopByOrderByIdDesc().getId() : 0) + 1
        );
        wtrEntity.setCreatedAt(Instant.now());
        wtrEntity.setUpdatedAt(Instant.now());
        wtrEntity.setIsActive(true);
        wtrEntity.setFromWhsCode(input.getWtrDTO().getFromWarehouseCode());
        wtrEntity.setToWhsCode(input.getWtrDTO().getToWarehouseCode());
        wtrEntity.setDocDate(Instant.now());
        wtrRepository.save(wtrEntity);

        // Lấy thông tin item
        List<ItemTransferEntity> itemTransferEntityList = new ArrayList<>();

        for (ItemTransferDTO itemDTO : input.getItemTransferDTOList()) {
            ItemTransferEntity itemTransferEntity = new ItemTransferEntity();
            itemTransferEntity.setWtrCode(wtrEntity.getWtrCode());
            itemTransferEntity.setItemCode(itemDTO.getItemCode());
            itemTransferEntity.setItemName(itemDTO.getItemName());
            itemTransferEntity.setUom((itemDTO.getUom()));
            itemTransferEntity.setFromWarehouseCode(itemDTO.getFromWarehouseCode());
            itemTransferEntity.setToWarehouseCode(itemDTO.getToWarehouseCode());
            itemTransferEntity.setRequestQuantity(itemDTO.getRequestQuantity());
            itemTransferEntity.setOpenQuantity(itemDTO.getOpenQuantity());
            itemTransferEntity.setTransferedQuantity(itemDTO.getActualQuantity() + itemDTO.getTransferedQuantity());
            itemTransferEntity.setActualQuantity(itemDTO.getActualQuantity());

            itemTransferEntityList.add(itemTransferEntity);

            // Thay đổi thông tin item của yêu cầu gốc
            ItemTransferEntity itemTransferOrigin= itemTransferRepository.findByTransferRequestCodeAndItemCode(input.getWtrDTO().getTransferRequestCode() , itemDTO.getItemCode());
            if ( itemTransferOrigin.getOpenQuantity() - itemDTO.getActualQuantity() < 0.0 ) {
                itemTransferOrigin.setOpenQuantity(0.0);
            }
            else {
                itemTransferOrigin.setOpenQuantity(itemTransferOrigin.getOpenQuantity() - itemDTO.getActualQuantity());
            }
            itemTransferOrigin.setTransferedQuantity(itemTransferOrigin.getTransferedQuantity() + itemDTO.getActualQuantity());
            itemTransferRepository.save(itemTransferOrigin);

        }
        List<ItemTransferEntity> savedItemTransfer = itemTransferRepository.saveAll(itemTransferEntityList);

        // Luu vị trí
        for (int i = 0; i < savedItemTransfer.size(); i++) {
            ItemTransferEntity savedItem = savedItemTransfer.get(i);
            ItemTransferDTO itemTransferDTO = input.getItemTransferDTOList().get(i);

            if (itemTransferDTO.getFormLocationItemTransferDTO() != null) {
                for (LocationItemTransferDTO locationItemTransferDTO : itemTransferDTO.getFormLocationItemTransferDTO()) {
                    LocationItemTransferEntity locationItemTransferEntity = new LocationItemTransferEntity();
                    locationItemTransferEntity.setWtrCode(wtrEntity.getWtrCode());
                    locationItemTransferEntity.setTransferItemId(savedItem.getId());
                    locationItemTransferEntity.setFromWarehouseCode(locationItemTransferDTO.getFromWarehouseCode());
                    locationItemTransferEntity.setFromLocationCode(locationItemTransferDTO.getFromLocationCode());
                    locationItemTransferEntity.setItemQuantity(locationItemTransferDTO.getItemQuantity());
                    locationItemTransferEntity.setPackageQuantity(locationItemTransferDTO.getPackageQuantity());

                    // check slg có nhỏ hơn slg tồn không
                    Double stockQuantity = stockLocationRepository.findStock(locationItemTransferDTO.getFromLocationCode(), itemTransferDTO.getItemCode());
                    if (itemTransferDTO.getActualQuantity() > stockQuantity) {
                        return new CommonResponse().errorCode("00").isOk(false).message("Tồn kho không đủ").data(null);
                    }
                    locationItemTransferRepository.save(locationItemTransferEntity);

                    // tác động tồn vào bảng wms_stock_location
                    Optional<StockLocationEntity> stockLocationEntity = stockLocationRepository.findByLocationCodeAndItemCodeAndIsActiveTrue(locationItemTransferDTO.getFromLocationCode(), savedItem.getItemCode());
                    if (stockLocationEntity != null ) {
                        StockLocationEntity stockLocation = stockLocationEntity.get();
                        stockLocation.setStockLocationQuantity(stockLocation.getStockLocationQuantity() - (locationItemTransferDTO.getItemQuantity() * locationItemTransferDTO.getPackageQuantity().doubleValue()));
                        stockLocationRepository.save(stockLocation);
                    }
                    else {
                        StockLocationEntity newStockLocation = new StockLocationEntity();
                        newStockLocation.setItemCode(savedItem.getItemCode());
                        newStockLocation.setItemName(savedItem.getItemName());
                        newStockLocation.setLocationName(locationItemTransferDTO.getFromLocationName());
                        newStockLocation.setLocationCode(locationItemTransferDTO.getFromLocationCode());
                        newStockLocation.setUom(savedItem.getUom());
                        newStockLocation.setWarehouseCode(savedItem.getFromWarehouseCode());
                        newStockLocation.setStockLocationQuantity(locationItemTransferDTO.getItemQuantity() * locationItemTransferDTO.getPackageQuantity().doubleValue());
                        stockLocationRepository.save(newStockLocation);
                    }

                    // tác động tồn vào bảng wms_stock_report
                    ItemGroupEntity itemGroupEntity = itemGroupRepository.findByItemCode(savedItem.getItemCode());
                    StockReportEntity stockReportEntity = new StockReportEntity();
                    stockReportEntity.setDocDate(Instant.now());
                    stockReportEntity.setInQuantity( 0.0 );
                    stockReportEntity.setItemCode(savedItem.getItemCode());
                    stockReportEntity.setItemName(savedItem.getItemName());
                    stockReportEntity.setOutQuantity( locationItemTransferDTO.getItemQuantity() * locationItemTransferDTO.getPackageQuantity().doubleValue());
                    stockReportEntity.setWarehouseCode(savedItem.getFromWarehouseCode());
                    stockReportEntity.setItemGroupId(itemGroupEntity.getItemGroupId());
                    stockReportEntity.setItemGroupName(itemGroupEntity.getItemGroupName());

                    stockReportEntityRepository.save(stockReportEntity);
                }
            }
            if (itemTransferDTO.getToLocationItemTransferDTO() != null) {
                for (LocationItemTransferDTO toLocationItemTransferDTO : itemTransferDTO.getToLocationItemTransferDTO()) {
                    LocationItemTransferEntity locationItemTransferEntity = new LocationItemTransferEntity();
                    locationItemTransferEntity.setWtrCode(wtrEntity.getWtrCode());
                    locationItemTransferEntity.setTransferItemId(savedItem.getId());
                    locationItemTransferEntity.setToWarehouseCode(toLocationItemTransferDTO.getToWarehouseCode());
                    locationItemTransferEntity.setToLocationCode(toLocationItemTransferDTO.getToLocationCode());
                    locationItemTransferEntity.setItemQuantity(toLocationItemTransferDTO.getItemQuantity());
                    locationItemTransferEntity.setPackageQuantity(toLocationItemTransferDTO.getPackageQuantity());

                    locationItemTransferRepository.save(locationItemTransferEntity);

                    // tác động tồn vào bảng wms_stock_location
                    Optional<StockLocationEntity> stockLocationEntity = stockLocationRepository.findByLocationCodeAndItemCodeAndIsActiveTrue(toLocationItemTransferDTO.getToLocationCode(), savedItem.getItemCode());
                    if (stockLocationEntity != null ) {
                        StockLocationEntity stockLocation = stockLocationEntity.get();
                        stockLocation.setStockLocationQuantity(stockLocation.getStockLocationQuantity() + (toLocationItemTransferDTO.getItemQuantity() * toLocationItemTransferDTO.getPackageQuantity().doubleValue()));
                        stockLocationRepository.save(stockLocation);
                    }
                    else {
                        StockLocationEntity newStockLocation = new StockLocationEntity();
                        newStockLocation.setItemCode(savedItem.getItemCode());
                        newStockLocation.setItemName(savedItem.getItemName());
                        newStockLocation.setLocationName(toLocationItemTransferDTO.getToLocationName());
                        newStockLocation.setLocationCode(toLocationItemTransferDTO.getToLocationCode());
                        newStockLocation.setUom(savedItem.getUom());
                        newStockLocation.setWarehouseCode(savedItem.getToWarehouseCode());
                        newStockLocation.setStockLocationQuantity(toLocationItemTransferDTO.getItemQuantity() * toLocationItemTransferDTO.getPackageQuantity().doubleValue());
                        stockLocationRepository.save(newStockLocation);
                    }

                    // tác động tồn vào bảng wms_stock_report
                    ItemGroupEntity itemGroupEntity = itemGroupRepository.findByItemCode(savedItem.getItemCode());
                    StockReportEntity stockReportEntity = new StockReportEntity();
                    stockReportEntity.setDocDate(Instant.now());
                    stockReportEntity.setOutQuantity( 0.0 );
                    stockReportEntity.setItemCode(savedItem.getItemCode());
                    stockReportEntity.setItemName(savedItem.getItemName());
                    stockReportEntity.setInQuantity( toLocationItemTransferDTO.getItemQuantity() * toLocationItemTransferDTO.getPackageQuantity().doubleValue());
                    stockReportEntity.setWarehouseCode(savedItem.getToWarehouseCode());
                    stockReportEntity.setItemGroupId(itemGroupEntity.getItemGroupId());
                    stockReportEntity.setItemGroupName(itemGroupEntity.getItemGroupName());

                    stockReportEntityRepository.save(stockReportEntity);

                }
            }

            // gửi mail
            mailService.sendMailWhenHaveNewGdn(
                emailConfigurationRepository.findById(9).orElse(null),
                wtrEntity.getWtrCode(),
                mailService.link + "/warehouse-transfer/list-warehouse-transfer-note/" + wtrEntity.getWtrCode()
            );
        }

        // kiểm tra đóng yêu cầu chuyển kho
        List<ItemTransferEntity> itemEntityList = itemTransferRepository.findByTransferRequestCode(input.getWtrDTO().getTransferRequestCode());
        TransferRequestEntity transferRequestOrigin = transferRequestRepository.findByTransferRequestCodeAndIsActiveTrue(input.getWtrDTO().getTransferRequestCode());


        boolean allClosed = itemEntityList.stream()
            .allMatch(item -> item.getOpenQuantity() == 0.0);

        transferRequestOrigin.setStatus(allClosed ? 3 : 4);
        transferRequestRepository.save(transferRequestOrigin);

        return new CommonResponse<>().success().message("Tạo phiếu thành công");
    }

    /**
     * lấy thông tin phiếu chuển kho
     */
    @Transactional
    public ResponseEntity<CommonResponse> getWtrDetail(String wtrCode) {
        WtrNewDTO data = new WtrNewDTO();

        // lấy dữ liệu wtrDTO
        QWTREntity qwtrEntity = QWTREntity.wTREntity;
        QItemTransferEntity qItemTransferEntity = QItemTransferEntity.itemTransferEntity;
        JPAQuery<WtrDTO> query = new JPAQuery(entityManager);
        query
            .select(
                new QWtrDTO(
                    qwtrEntity.id,
                    qwtrEntity.wtrCode,
                    qwtrEntity.transferRequestCode,
                    qwtrEntity.note,
                    qwtrEntity.wtrTypeId,
                    qwtrEntity.fromWhsCode,
                    qwtrEntity.toWhsCode,
                    qwtrEntity.sender,
                    qwtrEntity.receiver,
                    qwtrEntity.status,
                    qwtrEntity.createdAt,
                    qwtrEntity.createdBy,
                    qwtrEntity.updatedAt,
                    qwtrEntity.updatedBy,
                    qwtrEntity.transferDate,
                    qwtrEntity.receiveDate,
                    qwtrEntity.receivedDate,
                    qwtrEntity.bplName,
                    qwtrEntity.postDate,
                    qwtrEntity.docDate
                )
            )
            .from(qwtrEntity)
            .where(qwtrEntity.wtrCode.eq(wtrCode));
        data.setWtrDTO(query.fetchOne());
        // lấy dữ liệu item
        JPAQuery<ItemTransferDTO> itemTransferQuery = new JPAQuery<>(entityManager);
        itemTransferQuery
            .select(
                new QItemTransferDTO(
                    qItemTransferEntity.id,
                    qItemTransferEntity.itemCode,
                    qItemTransferEntity.itemName,
                    qItemTransferEntity.fromWarehouseCode,
                    qItemTransferEntity.toWarehouseCode,
                    qItemTransferEntity.uom,
                    qItemTransferEntity.requestQuantity,
                    qItemTransferEntity.openQuantity,
                    qItemTransferEntity.transferedQuantity,
                    qItemTransferEntity.actualQuantity
                )
            )
            .from(qItemTransferEntity)
            .where(qItemTransferEntity.wtrCode.eq(wtrCode).and(qItemTransferEntity.isActive.isTrue()));
        data.setItemTransferDTOList(itemTransferQuery.fetch());

        for (ItemTransferDTO itemTransfer : data.getItemTransferDTOList()) {
            QLocationItemTransferEntity qLocationItemTransferEntity = QLocationItemTransferEntity.locationItemTransferEntity;

            // lấy vị trí nguồn
            JPAQuery<LocationItemTransferDTO> fromLocationItemTransferQuery = new JPAQuery<>(entityManager);
            fromLocationItemTransferQuery
                .select(
                    new QLocationItemTransferDTO(
                        qLocationItemTransferEntity.fromWarehouseCode,
                        qLocationItemTransferEntity.fromLocationCode,
                        qLocationItemTransferEntity.fromLocationName,
                        qLocationItemTransferEntity.toWarehouseCode,
                        qLocationItemTransferEntity.toLocationCode,
                        qLocationItemTransferEntity.toLocationName,
                        qLocationItemTransferEntity.packageQuantity,
                        qLocationItemTransferEntity.itemQuantity
                    )
                )
                .from(qLocationItemTransferEntity)
                .where(
                    qLocationItemTransferEntity.wtrCode.eq(wtrCode)
                        .and(qLocationItemTransferEntity.transferItemId.eq(itemTransfer.getId()))
                        .and(qLocationItemTransferEntity.fromWarehouseCode.isNotNull())
                )
            ;
            itemTransfer.setFormLocationItemTransferDTO(fromLocationItemTransferQuery.fetch());

            // lấy vị trí đích
            JPAQuery<LocationItemTransferDTO> toLocationItemTransferQuery = new JPAQuery<>(entityManager);
            toLocationItemTransferQuery
                .select(
                    new QLocationItemTransferDTO(
                        qLocationItemTransferEntity.fromWarehouseCode,
                        qLocationItemTransferEntity.fromLocationCode,
                        qLocationItemTransferEntity.fromLocationName,
                        qLocationItemTransferEntity.toWarehouseCode,
                        qLocationItemTransferEntity.toLocationCode,
                        qLocationItemTransferEntity.toLocationName,
                        qLocationItemTransferEntity.packageQuantity,
                        qLocationItemTransferEntity.itemQuantity
                    )
                )
                .from(qLocationItemTransferEntity)
                .where(
                    qLocationItemTransferEntity.wtrCode.eq(wtrCode)
                        .and(qLocationItemTransferEntity.transferItemId.eq(itemTransfer.getId()))
                        .and(qLocationItemTransferEntity.toWarehouseCode.isNotNull())
                );
            itemTransfer.setToLocationItemTransferDTO(toLocationItemTransferQuery.fetch());
        }



        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().isOk(true).message("Thành công").data(data));
    }
}
