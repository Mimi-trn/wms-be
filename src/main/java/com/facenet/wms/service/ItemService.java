package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.Citt1CustomRepository;
import com.facenet.wms.repository.custom.CoittCitt1ViewRepositoryCustom;
import com.facenet.wms.repository.custom.CoittCustomRepository;
import com.facenet.wms.repository.custom.ItemCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.*;
import com.facenet.wms.service.utils.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.*;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ItemService {

    private final Logger log = LoggerFactory.getLogger(ItemService.class);

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CoittRepository coittRepository;

    @Autowired
    private Citt1Repository citt1Repository;

    @Autowired
    private CoittCustomRepository coittCustomRepository;

    @Autowired
    private Citt1CustomRepository citt1CustomRepository;

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private ItemCustomRepository itemCustomRepository;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private CoittEntityMapper coittEntityMapper;

    @Autowired
    private StockService stockService;

    @Autowired
    private Citt1EntityMapper citt1EntityMapper;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private InventoryFormRepository inventoryFormRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private PackageMapper packageMapper;

    @Autowired
    private LocationPackageMapper locationPackageMapper;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private WoProductExportRepository woProductExportRepository;

    @Autowired
    private MDMService mdmService;

    @Autowired
    PurchaseOrderItemRepository purchaseOrderItemRepository;

    @Autowired
    private CoittCitt1ViewRepository coittCitt1ViewRepository;

    @Autowired
    private CoittCitt1ViewMapper coittCitt1ViewMapper;

    @Autowired
    private CoittCitt1ViewRepositoryCustom coittCitt1ViewRepositoryCustom;

    @Autowired
    private EntityManager entityManager;

    private List<CoittDTO> paginate(List<CoittDTO> items, int page, int pageSize) {
        if (pageSize == 0) {
            return items;
        }
        int fromIndex = page * pageSize;
        if (fromIndex >= items.size()) {
            return Collections.emptyList();
        }
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        return items.subList(fromIndex, toIndex);
    }

    public PageResponse<List<ItemGroupEntity>> getAllItems(PageFilterInput2<ItemGroupDTO> input) {

        Pageable pageable = PageRequest.of(input.getPageNumber(), input.getPageSize());

        QItemGroupEntity qItemGroupEntity = QItemGroupEntity.itemGroupEntity;

        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);

        // Base query
        JPAQuery<ItemGroupEntity> query = queryFactory.selectFrom(qItemGroupEntity);

        // WHERE conditions
        BooleanBuilder where = new BooleanBuilder();
        // TODO: add conditions from input
        // if (input.getFilter().getName() != null) { ... }

        query.where(where);

        // Total count BEFORE paging
        long totalCount = query.clone().fetchCount();

        // Apply pagination
        query.limit(pageable.getPageSize())
            .offset(pageable.getOffset());

        // Fetch paged data
        List<ItemGroupEntity> result = query.fetch();

        return new PageResponse<List<ItemGroupEntity>>()
            .data(result)
            .dataCount(totalCount)
            .success();
    }

    public ResponseEntity<?> getItemGroupList() {
        List<Integer> itemGroupList = coittRepository.findAllItemGroupCode();
        if (itemGroupList.size() == 0) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Don't have any item groups", false));
        }
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<Integer>>(itemGroupList.size()).success().data(itemGroupList));
    }

    public ResponseEntity<?> createListItems(List<ItemDTO> input) {
        if (input.size() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Invalid input data"));
        }
        itemRepository.saveAll(itemMapper.toEntity(input));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Create list items successfully"));
    }

    public ResponseEntity<?> updateListItems(List<ItemDTO> input) {
        if (input.size() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Invalid input data"));
        }
        for (ItemDTO itemDTO : input) {
            itemRepository
                .findById(itemDTO.getId())
                .ifPresent(itemEntity -> {
                    itemEntity.setItemType(itemDTO.getItemType());
                    itemEntity.setNote(itemDTO.getNote());
                    itemEntity.setStatus(1);
                });
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Update list items successfully"));
    }

    public ResponseEntity<?> findStockImportHistoryByLogicalWarehouse(
        PageFilterInput<StockDTO> filterInput,
        String productCode,
        String warehouseCode
    ) {
        if (warehouseCode == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Missing stock id"));
        }
        filterInput.getFilter().setProductCode(productCode);
        filterInput.getFilter().setWarehouseCode(warehouseCode);
        Page<StockDTO> result = itemCustomRepository.findStockImportHistoryByLogicalWarehouse(filterInput, filterInput.getPageable());
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<?> changeStatusToWaitQc(String code, List<ItemDTO> input) {
        if (input.size() == 0) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("No goods have been sent"));
        }
        if (code == null) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Invalid import request code"));
        }
        for (ItemDTO itemDTO : input) {
            itemRepository
                .findById(itemDTO.getId())
                .ifPresent(item -> {
                    item.setStatus(1);
                    item.setNumberOfQc(item.getNumberOfQc() + 1);
                });
        }
        List<ImportRequestEntity> list = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(code);
        if (list.size() == 0) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new CommonResponse<>().isOk(false).message("Don't have any import request "));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Change status list item successfully"));
    }

    /**
     * Xóa các bản ghi không còn trong danh sách hàng hóa của mã yêu cầu
     *
     * @param importCode
     * @param itemList
     */
    public void updateItemsNotInListByImportCode(String importCode, List<ItemDTO> itemList) {
        List<ItemEntity> itemEntityList = itemRepository.findAllByImportRequestCodeAndIsActiveTrue(importCode);
        ImportRequestEntity importRequestEntity = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(importCode).get(0);
        if (itemEntityList == null) {
            log.trace("No item to delete");
        } else {
            for (ItemEntity item : itemEntityList) {
                if (importRequestEntity.getImportType() == Constants.IMPORT_TYPE_PRODUCT) {
                    if (itemList.stream().noneMatch(p -> p.getId().equals(item.getId()))) {
                        item.setIsActive(false);
                    }
                } else {
                    if (itemList.stream().noneMatch(p -> p.getId().equals(item.getId()))) {
                        item.setImportRequestCode(null);
                        item.setRequestQuantity(null);
                        item.setIqcStatus(null);
                        item.setStatus(null);
                    }
                }
            }
            itemRepository.saveAll(itemEntityList);
            log.trace("delete items success");
        }
    }

    public void updateItemsNotInListByGrnCode(String grnCode, List<ItemDTO> itemList) {
        List<ItemEntity> itemEntityList = itemRepository.findAllByGrnCodeAndIsActiveTrue(grnCode);
        if (itemEntityList == null) {
            log.trace("No item to delete");
        } else {
            for (ItemEntity item : itemEntityList) {
                if (itemList.stream().noneMatch(p -> p.getId().equals(item.getId()))) {
                    item.setActualQuantity(null);
                }
            }
            itemRepository.saveAll(itemEntityList);
            log.trace("delete items success");
        }
    }

    /**
     * Lưu/Cập nhật danh sách hàng hóa trong db
     * Nếu Nhập kho mua hàng / nhập kho ký gửi
     * => hàng hóa tồn trước đó (Từ tạo PO, tạo HĐKG), cập nhật hàng hóa
     * Nếu Nhập kho TP/BTP => trạng thái IQC thành công (không có bước IQC)
     * Set số lượng mở nếu không phải nhập kho hdkg và nhập kho khác
     *
     * @param importRequestEntity yêu cầu
     * @param input               danh sách hàng hóa trong yêu cầu
     * @param isDraft             nếu = true sẽ không chuyển status
     */
    @Transactional
    public void createListItemByImportRequestCode(ImportRequestEntity importRequestEntity, List<ItemDTO> input, Boolean isDraft) {
        if (input.size() == 0) {
        }
        ItemEntity itemEntity;
        List<ItemEntity> itemEntityList = new ArrayList<>();
        for (ItemDTO itemDTO : input) {
            // Nếu loại nhập kho mua hàng hoặc hdkg:
            // tìm các hàng hóa đã có trong bảng theo id
            // Cập nhật các trường của bản ghi đó
            if (importRequestEntity.getImportType() == Constants.IMPORT_TYPE_CONSIGNMENT) {
                itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());
                itemEntity.setImportRequestCode(importRequestEntity.getImportRequestCode());
                itemEntity.setNote(itemDTO.getNote());
                itemEntity.setInventoryQuantity(0.00);
                itemEntity.setOpenQuantity(itemDTO.getRequestQuantity());
                itemEntity.setExpiredDate(itemDTO.getExpiredDate());
                if (isDraft) {
                    itemEntity.setStatus(null);
                } else {
                    itemEntity.setStatus(Constants.ITEM.STATUS_QC_PASS);
                    itemEntity.setWarehouseCode(itemDTO.getWarehouseCode());
                }
                itemEntity.setInventoryQuantity(0.00);
                itemEntity.setOpenQuantity(itemDTO.getRequestQuantity());
                itemRepository.save(itemEntity);
            } else { // Nếu là 5 loại nhập còn lại thì thêm mới bản ghi
                ItemEntity entity = new ItemEntity();

                entity.setImportRequestCode(importRequestEntity.getImportRequestCode());
                entity.setNumberOfQc(1);

                if (
                    !importRequestEntity.getImportType().equals(Constants.IMPORT_TYPE_OTHER) &&
                        !importRequestEntity.getImportType().equals(Constants.IMPORT_TYPE_PURCHASE)
                ) {
                    entity.setOpenQuantity(itemDTO.getRequestQuantity());
                    entity.setWarehouseCode(itemDTO.getWarehouseCode());
                }

                entity.setWarehouseCode(itemDTO.getWarehouseCode());
                entity.setRequestQuantity(itemDTO.getRequestQuantity());
                if (importRequestEntity.getImportType() == 2 || importRequestEntity.getImportType() == 6) {
                    entity.setProductCode(itemDTO.getProductCode());
                }
                else {
                    entity.setProductCode(itemDTO.getItemCode());
                }
                entity.setItemName(itemDTO.getItemName());
                entity.setDescription(itemDTO.getDescription());
                entity.setUom(itemDTO.getUom());


                if (isDraft) {
                    entity.setStatus(null);
                } else {
                    if (importRequestEntity.getImportType().equals(Constants.IMPORT_TYPE_PURCHASE)) {
                        entity.setStatus(Constants.ITEM.STATUS_SEND_IQC);
                        purchaseOrderItemRepository.updateOpenQuantityById(
                            itemDTO.getPoItemId(), itemDTO.getQcQuantity()
                        );
                        entity.setWarehouseCode(itemDTO.getWarehouseCode());
                        entity.setUom(itemDTO.getUom());
                        entity.setRequestQuantity(itemDTO.getRequestQuantity());
                    } else {
                        entity.setStatus(Constants.ITEM.STATUS_QC_PASS);
                    }
                }

                entity.setInventoryQuantity(0.00);
                entity.setOpenQuantity(itemDTO.getRequestQuantity());
                entity.setLineNumber(0);
                entity.setVendorCode(importRequestEntity.getVendorCode());

                itemEntityList.add(entity);
            }
        }

        itemRepository.saveAll(itemEntityList);
    }

    /**
     * Cập nhật danh sách hàng hóa khi cập nhật yêu cầu
     * Xóa các hàng hóa trước đó thuộc yêu cầu nhưng không trong danh sách
     *
     * @param code     mã yêu cầu nhập kho
     * @param itemList danh sách hàng hóa
     * @param isDraft
     */
    public void updateListItemByImportRequestCode(String code, List<ItemDTO> itemList, Boolean isDraft) {
        ImportRequestEntity importRequestEntity = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(code).get(0);
        if (itemList.size() == 0) {
        } else {
            ItemEntity itemEntity;
            //Cập nhật các hàng hóa từng thuộc yêu cầu nhưng giờ không còn nữa
            updateItemsNotInListByImportCode(code, itemList);
            for (ItemDTO itemDTO : itemList) {
                if (itemDTO.getId() == null) {
                    itemEntity = itemMapper.toEntity(itemDTO);
                    if (importRequestEntity.getImportType() == Constants.IMPORT_TYPE_PRODUCT) {
                        WoProductExportEntity woProductExportEntity = woProductExportRepository.findByWoCodeAndProductCodeAndIsActiveTrue(
                            importRequestEntity.getWoCode(),
                            itemDTO.getProductCode()
                        );
                        if (woProductExportEntity == null) {
                            throw new CustomException(
                                HttpStatus.NOT_FOUND,
                                "not.found",
                                "woProduct: " + itemDTO.getProductCode() + " - " + importRequestEntity.getWoCode()
                            );
                        }
                        itemEntity.setProductId(woProductExportEntity.getId());
                        itemEntity.setItemName(woProductExportEntity.getItemName());
                        itemEntity.setDescription(woProductExportEntity.getDescription());
                        itemEntity.setUom(woProductExportEntity.getUom());
                    }
                } else {
                    itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());
                    itemMapper.updateFromDTO(itemEntity, itemDTO);
                }
                itemEntity.setImportRequestCode(code);
                if (isDraft) {
                    itemEntity.setStatus(null);
                } else {
                    if (importRequestEntity.getImportType().equals(Constants.IMPORT_TYPE_PURCHASE)) {
                        itemEntity.setStatus(Constants.ITEM.STATUS_SEND_IQC);
                        //TODO: Cập nhật số lượng chưa QC
                        purchaseOrderItemRepository.updateOpenQuantityById(itemEntity.getPoItemId(), itemEntity.getQcQuantity());
                    } else {
                        if (importRequestEntity.getImportType().equals(Constants.IMPORT_TYPE_CONSIGNMENT)) {
                            itemEntity.setOpenQuantity(itemEntity.getRequestQuantity());
                        }
                        itemEntity.setStatus(Constants.ITEM.STATUS_QC_PASS);
                    }
                }
                itemRepository.save(itemEntity);
            }
        }
    }

    public void updateListItemByGrnCode(String code, List<ItemDTO> itemList) {
        if (itemList.size() == 0) {
        } else {
            ItemEntity itemEntity;
            updateItemsNotInListByGrnCode(code, itemList);
            for (ItemDTO itemDTO : itemList) {
                itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());
                itemEntity.setActualQuantity(itemDTO.getActualQuantity());
                itemRepository.save(itemEntity);
            }
        }
    }

    /**
     * Cập nhật số lượng bảng item, packake và locationPackage, Tồn kho
     * locationPackage: gán packageId rồi lưu vào db
     * package: gán grnCode, itemId, cập nhật trạng thái -> Đã gán vị trí rồi lưu vào db
     * item: cập nhật số lượng chờ nhập kho (openQuantity).
     * Kiểm tra nếu số lượng chờ nhập <= 0 -> đổi trạng thái thành đã nhập kho
     *
     * @param grnEntity
     * @param itemList
     */
    public void updateListItemByGrnCodeV2(GrnEntity grnEntity, List<ItemDTO> itemList) {
        if (itemList.size() == 0) {
        } else {
            ItemEntity itemEntity;
            WoProductExportEntity woProductExportEntity;
            //            updateItemsNotInListByGrnCode(grnCode, itemList);
            for (ItemDTO itemDTO : itemList) {
                itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());

                // Với danh sách kiện: gán grnCode, itemId, trạng thái -> Đã gán vị trí rồi lưu vào db
                for (PackageDTO packageDTO : itemDTO.getListPackage()) {
                    packageDTO.setItemId(itemEntity.getId());
                    packageDTO.setGrnCode(grnEntity.getGrnCode());
                    packageDTO.setStatus(Constants.PACKAGE_STATUS_LOCATION_ASSIGNED);
                    packageDTO.setImportPackageQuantity(packageDTO.getPackageQuantity());
                    packageDTO.setWarehouseCode(packageDTO.getWarehouseCode());
                }
                if (grnEntity.getImportType() == Constants.IMPORT_TYPE_CONSIGNMENT) {
                    itemEntity.setStatus(Constants.ITEM.STATUS_IMPORT_DONE);
                    itemEntity.setOpenQuantity(0D);
                } else {
                    if (grnEntity.getImportType() == Constants.IMPORT_TYPE_PRODUCT) {
                        woProductExportEntity = woProductExportRepository.findByIdAndIsActiveTrue(itemEntity.getProductId());
                        //cập nhật số lượng đã nhập của thành phẩm
                        woProductExportEntity.setImportQuantity(
                            (woProductExportEntity.getImportQuantity() > 0 ? woProductExportEntity.getImportQuantity() : 0) +
                                itemDTO.getActualQuantity()
                        );
                    }
                    itemEntity.setOpenQuantity(itemEntity.getOpenQuantity() - itemDTO.getActualQuantity());
                    if (itemEntity.getOpenQuantity() <= 0) {
                        itemEntity.setStatus(Constants.ITEM.STATUS_IMPORT_DONE);
                    }
                }

                // thay đổi tồn kho
                stockService.CreateOrUpdateStockQuantity(itemEntity, grnEntity.getImportType(), itemDTO.getActualQuantity());
                itemRepository.save(itemEntity);
            }
        }
    }

    public void updateListItemByGrnCodeDraftV2(GrnEntity grnEntity, List<ItemDTO> itemList) {
        PackageEntity packageEntity;
        if (itemList.size() == 0) {
        } else {
            ItemEntity itemEntity;
            //            updateItemsNotInListByGrnCode(grnCode, itemList);
            for (ItemDTO itemDTO : itemList) {
                itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());
                for (PackageDTO packageDTO : itemDTO.getListPackage()) {
                    packageDTO.setItemId(itemEntity.getId());
                    packageDTO.setGrnCode(grnEntity.getGrnCode());
                    packageEntity = packageRepository.save(packageMapper.toEntity(packageDTO));
                    //                    if (packageDTO.getListLocationPackage().size() != 0) {
                    //                        for (LocationPackageDTO locationPackageDTO : packageDTO.getListLocationPackage()) {
                    //                            locationPackageDTO.setPackageId(packageEntity.getId());
                    //                            locationPackageRepository.save(locationPackageMapper.toEntity(locationPackageDTO));
                    //                        }
                    //                    }
                }
                itemRepository.save(itemEntity);
            }
        }
    }

    public CommonResponse getProductList(PageFilterInput2<CoittDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageNumber(), input.getPageSize());
        }
        Page<CoittEntity> coittEntities = coittCustomRepository.getAll(input, pageable);
        List<CoittEntity> list = coittEntities.getContent();

        List<CoittDTO> resultList = new ArrayList<>();
        for (CoittEntity coittEntity : list) {
            resultList.add(coittEntityMapper.toDto(coittEntity));
        }
        return (PageResponse<List<CoittDTO>>) new PageResponse<List<CoittDTO>>(coittEntities.getTotalElements()).success().data(resultList);
    }

    public ResponseEntity<?> getItemForQrCode(PageFilterInput<ItemDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<ItemDTO> result = itemCustomRepository.findItemForQrCode(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<ItemDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public PageResponse<List<ItemDTO>> getItemForInventory(PageFilterInput<ItemDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<ItemDTO> itemDTOS = itemCustomRepository.getItemForInventory(input, pageable);
        return new PageResponse().data(itemDTOS.getContent()).dataCount(itemDTOS.getTotalElements()).success();
    }

//    public PageResponse<List<CoittDTO>> getItemInWarehouse(PageFilterInput2<CoittDTO> input, Integer warehouseId) {
//        WarehouseEntity warehouseEntity = warehouseRepository.findById(warehouseId).orElse(null);
//        PageResponse<List<CoittDTO>> pageResponse = getAllItems(input);
//        for (CoittDTO coittDTO : pageResponse.getData()) {
//            StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
//                coittDTO.getProductCode(),
//                warehouseEntity.getWarehouseCode()
//            );
//            if (stockEntity != null) {
//                coittDTO.setQuantity(stockEntity.getRemainQuantity());
//            } else {
//                coittDTO.setQuantity(0D);
//            }
//        }
//        return pageResponse;
//    }

    public CommonResponse deleteItem(Integer id) {
        ItemEntity item = itemRepository.findById(id).orElse(null);
        if (item != null) {
            item.setIsActive(false);
            itemRepository.save(item);
        } else {
            throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        }
        return new CommonResponse().success();
    }

    /**
     * Cập nhật trạng thái hàng hóa sau khi qc (QMS dùng)
     * Sau khi đổi trạng thái hàng hóa, kiểm tra để đổi trạng thái yêu cầu iqc tương ứng
     *
     * @param itemDTOList
     * @return
     */
    public ResponseEntity<?> updateStatusAfterQc(List<ItemDTO> itemDTOList) throws JsonProcessingException {
        ImportRequestEntity importRequestEntity = importRequestRepository
            .findByImportRequestCodeAndIsActiveTrue(itemDTOList.get(0).getImportRequestCode())
            .get(0);
        for (ItemDTO itemDTO : itemDTOList) {
            if (
                StringUtils.isEmpty(itemDTO.getImportRequestCode()) ||
                    StringUtils.isEmpty(itemDTO.getProductCode()) ||
                    itemDTO.getStatus() == null
            ) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.param");
            }
            if (importRequestRepository.findByImportRequestCodeAndIsActiveTrue(itemDTO.getImportRequestCode()).size() == 0) {
                throw new CustomException(HttpStatus.NOT_FOUND, "not.found", "import request");
            }
            ItemEntity itemEntity = itemRepository.findByImportRequestCodeAndAndProductCodeAndIsActiveTrue(itemDTO.getImportRequestCode(), itemDTO.getProductCode());
            if (itemEntity == null) {
                throw new CustomException(HttpStatus.NOT_FOUND, "item.notfound");
            }

//            if (itemDTO.getStatus().equals(Constants.ITEM.STATUS_QC_PASS)) {
//                itemEntity.setRequestQuantity(itemEntity.getQcQuantity());
//                itemEntity.setOpenQuantity(itemEntity.getQcQuantity());
//            }
            itemEntity.setStatus(itemDTO.getStatus());
            itemRepository.save(itemEntity);
        }
        //Kiểm tra trong yêu cầu có tồn tại hàng hóa ở trạng thái rồi đổi trạng thái yêu cầu:
        //Nếu có qc pass -> chờ nhập kho
        if (itemRepository.isItemExistsByStatus(importRequestEntity.getImportRequestCode(), Constants.ITEM.STATUS_QC_PASS)) {
            importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
            //Gửi thông báo tới bộ phận mua hàng sau khi qc xong hàng hóa
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IQC_QC, importRequestEntity.getImportRequestCode());
            //Gửi thông báo tới bộ phận thủ kho khi có yêu cầu nhập kho mới
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IMPORT_REQUEST_CREATE, importRequestEntity.getImportRequestCode());
        } else { //Nếu không có iqc pass và có iqc fail -> Chờ xử lý
            if (itemRepository.isItemExistsByStatus(importRequestEntity.getImportRequestCode(), Constants.ITEM.STATUS_QC_FAIL)) {
                importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_REFUSE_IMPORT);
                webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_IQC_QC, importRequestEntity.getImportRequestCode());
            } //Nếu có item chờ iqc -> đang iqc
            else if (
                itemRepository.isItemExistsByStatus(importRequestEntity.getImportRequestCode(), Constants.ITEM.STATUS_SEND_IQC)
            ) {
                importRequestEntity.setStatus(Constants.IQC.STATUS_QCING);
            }
        }
        importRequestRepository.save(importRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Cập nhật trạng thái thành công"));
    }

    /**
     * Lưu/Cập nhật danh sách hàng hóa trong db
     * Nếu Nhập kho mua hàng / nhập kho ký gửi
     * => hàng hóa tồn trước đó (Từ tạo PO, tạo HĐKG), cập nhật hàng hóa
     * Nếu Nhập kho TP/BTP => trạng thái IQC thành công (không có bước IQC)
     * Set số lượng mở nếu không phải nhập kho hdkg và nhập kho khác
     *
     * @param importRequestEntity yêu cầu
     * @param input               danh sách hàng hóa trong yêu cầu
     * @param isDraft             nếu = true sẽ không chuyển status
     */
    public void createListItemByCodeQms(ImportRequestEntity importRequestEntity, List<QmsMksItemsDTO> input, Boolean isDraft) {
        if (input.size() == 0) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "itemList");
        }
        for (QmsMksItemsDTO itemDTO : input) {
            CoittDTO coittDTO = mdmService.callApiGetItemInfo(itemDTO.getProductCode());
            if (importRequestEntity.getImportType().equals(Constants.IMPORT_TYPE_PRODUCT)) {
                //Gán các trường thông tin theo product
                WoProductExportEntity woProductExportEntity = woProductExportRepository.findFirstByWoCodeAndProductCodeAndIsActiveTrue(
                    importRequestEntity.getWoCode(),
                    itemDTO.getProductCode()
                );
                if (woProductExportEntity == null) {
                    throw new CustomException(
                        HttpStatus.NOT_FOUND,
                        "not.found",
                        "woProduct: " + itemDTO.getProductCode() + " - " + importRequestEntity.getWoCode()
                    );
                }
                itemDTO.setProductId(woProductExportEntity.getId());
                itemDTO.setOpenQuantity(itemDTO.getRequestQuantity());
            }
            if (importRequestEntity.getImportType().equals(Constants.IMPORT_TYPE_FAULT)) {
                if (itemDTO.getRequestQuantityNg() != null) {
                    itemDTO.setRequestQuantity(itemDTO.getRequestQuantityNg());
                    itemDTO.setOpenQuantity(itemDTO.getRequestQuantityNg());
                }
            }
            if (coittDTO != null) {
                itemDTO.setItemName(coittDTO.getProName());
                itemDTO.setDescription(coittDTO.getProDesc());
                itemDTO.setUom(coittDTO.getUnit());
            }
            itemDTO.setImportRequestCode(importRequestEntity.getImportRequestCode());
            itemDTO.setNumberOfQc(1);
            if (isDraft) {
                itemDTO.setStatus(null);
            } else {
                itemDTO.setStatus(Constants.ITEM.STATUS_QC_PASS);
                // Cập nhật số lượng hoàn thành của thành phẩm
                //                woProductExportEntity.setCompletedQuantity(itemDTO.getRequestQuantity());
                //                woProductExportRepository.save(woProductExportEntity);
            }
            itemDTO.setWarehouseCode(itemDTO.getWarehouse());
            itemDTO.setInventoryQuantity(0.0);
            itemRepository.save(itemMapper.toEntityQms(itemDTO));
        }
    }

    /**
     * Cập nhật danh sách hàng hóa sau khi yêu cầu bị từ chối
     *
     * @param itemList danh sách hàng hóa
     * @param isDraft
     */
    public void updateListItemByImportRequestCodeAfterRefuse(List<ItemDTO> itemList, Boolean isDraft) {
        if (itemList.size() == 0) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "itemList");
        } else {
            ItemEntity itemEntity;
            for (ItemDTO itemDTO : itemList) {
                if (itemDTO.getId() == null) {
                    throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "itemId");
                } else {
                    itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());
                    //                if (importRequestEntity.getImportType() == Constants.IMPORT_TYPE_PURCHASE) {
                    //                    itemEntity.setStatus(Constants.ITEM.STATUS_SEND_IQC);
                    //                    itemEntity.setOpenQuantity(itemEntity.getRequestQuantity());
                    //                } else {
                    //                    if (importRequestEntity.getImportType() != Constants.IMPORT_TYPE_CONSIGNMENT) {
                    //                        itemEntity.setOpenQuantity(itemEntity.getRequestQuantity());
                    //                    }
                    //                    itemEntity.setStatus(Constants.ITEM.STATUS_QC_PASS);
                    //                }
                    itemEntity.setRequestQuantity(itemDTO.getRequestQuantity());
                    itemEntity.setOpenQuantity(itemDTO.getRequestQuantity());
                }
                itemRepository.save(itemEntity);
            }
        }
    }

    public ResponseEntity<?> getStockListForReport(PageFilterInput<StockDTO> filterInput) {
        Page<StockDTO> itemDTOPage = itemCustomRepository.findAllStockProductCode(filterInput, filterInput.getPageable());
        return ResponseEntity.ok(new PageResponse<>(itemDTOPage).success().data(itemDTOPage.getContent()));
    }

    /**
     * Lấy lịch sử nhập kho nhóm theo phiếu
     *
     * @param filterInput
     * @param productCode
     * @param locationWarehouseCode
     * @return
     */
    public ResponseEntity<?> findStockImportHistoryByPhysicalWarehouse(
        PageFilterInput<StockDTO> filterInput,
        String productCode,
        String locationWarehouseCode
    ) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        filterInput.getFilter().setProductCode(productCode);
        filterInput.getFilter().setLocationWarehouseCode(locationWarehouseCode);
        Page<StockDTO> result = itemCustomRepository.findStockImportHistoryByPhysicalWarehouse(filterInput, pageable);
        result
            .getContent()
            .stream()
            .forEach(foo -> {
                if (foo.getRemainQuantity() == null) {
                    foo.setRemainQuantity(0D);
                }
                if (foo.getImportQuantity() == null) {
                    foo.setImportQuantity(0D);
                }
            });
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public List<ApsMksItemsDTO> getFinalQcQuantity(List<String> productCodeList) {
        return itemCustomRepository.getFinalQcQuantity(productCodeList);
    }

    public ApsMksItemsDTO ObjectToApsMksItemsDTO(Object[] input) {
        ApsMksItemsDTO dto = new ApsMksItemsDTO();
        dto.setProductCode((String) input[0]);
        if (input[1] == null) {
            dto.setImportQuantity(0D);
        } else {
            dto.setImportQuantity((Double) input[1]);
        }
        return dto;
    }
}
