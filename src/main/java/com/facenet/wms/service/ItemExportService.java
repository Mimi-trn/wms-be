package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.ItemExportCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.ExportItemListRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.*;
import com.facenet.wms.service.utils.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.oauth2.sdk.util.CollectionUtils;
import java.util.*;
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
public class ItemExportService {

    private final Logger log = LoggerFactory.getLogger(ItemExportService.class);

    @Autowired
    private ItemExportRepository itemExportRepository;

    @Autowired
    private ItemExportCustomRepository itemExportCustomRepository;

    @Autowired
    private ExportRequestRepository exportRequestRepository;

    @Autowired
    private ItemExportMapper itemExportMapper;

    @Autowired
    private WoMaterialExportService woMaterialExportService;

    @Autowired
    private WoProductExportService woProductExportService;

    @Autowired
    private ExportItemLocationPackageRepository exportItemLocationPackageRepository;

    @Autowired
    private ExportItemLocationPackageMapper exportItemLocationPackageMapper;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private APSService apsService;

    @Autowired
    private StockService stockService;

    @Autowired
    private PackageService packageService;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private WoProductExportRepository woProductExportRepository;

    @Autowired
    private WoMaterialExportRepository woMaterialExportRepository;

    @Autowired
    private WoProductExportMapper woProductExportMapper;

    @Autowired
    private WoMaterialExportMapper woMaterialExportMapper;

    public void createListItemExportRequest(ExportRequestEntity exportRequestEntity, List<ItemExportDTO> itemList) {
        List<String> itemCodeList = new ArrayList<>();
        Map<String, ItemExportDTO> itemExportDTOMap = new HashMap<>();
        ItemExportDTO currentDTO;
        for (ItemExportDTO itemExportDTO : itemList) {
            if (itemExportDTO.getRequestQuantity() != null && itemExportDTO.getRequestQuantity() == 0) {
                continue;
            }
            //Gộp các bản ghi có trùng mã itemCode;
            if (itemCodeList.contains(itemExportDTO.getItemCode())) {
                currentDTO = itemExportDTOMap.get(itemExportDTO.getItemCode());
                currentDTO.setRequestQuantity(currentDTO.getRequestQuantity() + itemExportDTO.getRequestQuantity());
                currentDTO.setUnexportedQuantity(currentDTO.getRequestQuantity());
                currentDTO.setIssuedQuantity(0.00);
                currentDTO.setItemCode(itemExportDTO.getItemCode());
                currentDTO.setProductId(itemExportDTO.getId());
            } else {
                itemCodeList.add(itemExportDTO.getItemCode());
                itemExportDTO.setExportRequestCode(exportRequestEntity.getExportRequestCode());
                itemExportDTO.setUnexportedQuantity(itemExportDTO.getRequestQuantity());
                itemExportDTO.setIssuedQuantity(0.00);
                itemExportDTO.setWoCode(exportRequestEntity.getWoCode());
                itemExportDTO.setProductId(itemExportDTO.getId());
                itemExportDTO.setItemCode(itemExportDTO.getItemCode());
                itemExportDTOMap.put(itemExportDTO.getItemCode(), itemExportDTO);
            }
        }
        List<ItemExportDTO> list = new ArrayList<ItemExportDTO>(itemExportDTOMap.values());
        itemExportRepository.saveAll(itemExportMapper.toEntity(list));
    }

    public void updateListItemByExportRequest(String code, List<ItemExportDTO> itemList, Boolean isDraft) {
        if (itemList.size() == 0) {} else {
            ExportRequestEntity exportRequestEntity = exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(code);
            ItemExportEntity itemExportEntity;
            deleteItemsByExportCodeNotInList(code, itemList);
            if (exportRequestEntity.getExportType() == Constants.EXPORT_TYPE_MATERIAL) {
                for (ItemExportDTO itemExportDTO : itemList) {
                    if (itemExportDTO.getId() == null) {
                        itemExportEntity = itemExportMapper.toEntity(itemExportDTO);
                        itemExportEntity.setExportRequestCode(code);
                    } else {
                        itemExportEntity = itemExportRepository.findByIdAndIsActiveTrue(itemExportDTO.getId());
                        itemExportEntity.setRequestQuantity(itemExportDTO.getRequestQuantity());
                        itemExportEntity.setNote(itemExportDTO.getNote());
                    }
                    itemExportEntity.setUnexportedQuantity(itemExportEntity.getRequestQuantity());
                    itemExportRepository.save(itemExportEntity);
                }
            } else {
                for (ItemExportDTO itemExportDTO : itemList) {
                    if (itemExportDTO.getId() == null) {
                        itemExportEntity = itemExportMapper.toEntity(itemExportDTO);
                        itemExportEntity.setExportRequestCode(code);
                    } else {
                        itemExportEntity = itemExportRepository.findByIdAndIsActiveTrue(itemExportDTO.getId());
                        itemExportEntity.setRequestQuantity(itemExportDTO.getRequestQuantity());
                        itemExportEntity.setNote(itemExportDTO.getNote());
                    }
                    itemExportRepository.save(itemExportEntity);
                }
            }
        }
    }

    public void deleteItemsByExportCodeNotInList(String exportCode, List<ItemExportDTO> itemList) {
        List<ItemExportEntity> itemEntityList = itemExportRepository.findAllByExportRequestCodeAndIsActiveTrue(exportCode);
        if (itemEntityList == null) {
            log.trace("No item to delete");
        } else {
            for (ItemExportEntity item : itemEntityList) {
                if (itemList.stream().noneMatch(p -> p.getId() != null && p.getId().equals(item.getId()))) {
                    item.setRequestQuantity(null);
                    item.setExportRequestCode(null);
                    item.setNote(null);
                }
            }
            itemExportRepository.saveAll(itemEntityList);
            log.trace("delete items success");
        }
    }

    public void deleteItemsByGdnNotInListV2(Integer exportItemId, String gdnCode, List<ExportItemLocationPackageDTO> exportPackageList) {
        List<ExportItemLocationPackageEntity> packageList =
            exportItemLocationPackageRepository.findAllByExportItemIdAndGdnCodeAndIsActiveTrue(exportItemId, gdnCode);
        if (packageList == null) {
            log.trace("No item to delete");
        } else {
            for (ExportItemLocationPackageEntity item : packageList) {
                if (exportPackageList.stream().noneMatch(p -> p.getId() != null && p.getId().equals(item.getId()))) {
                    item.setIsActive(false);
                }
            }
            exportItemLocationPackageRepository.saveAll(packageList);
            log.trace("delete items success");
        }
    }

    public void updateItemsByGdnV2(Integer exportItemId, GdnEntity gdnEntity, List<ExportItemLocationPackageDTO> exportPackageList) {
        if (exportPackageList.size() == 0) {} else {
            ExportItemLocationPackageEntity exportItemLocationPackageEntity;
            deleteItemsByGdnNotInListV2(exportItemId, gdnEntity.getGdnCode(), exportPackageList);
            for (ExportItemLocationPackageDTO exportItemLocationPackageDTO : exportPackageList) {
                if (exportItemLocationPackageDTO.getId() == null) {
                    exportItemLocationPackageEntity = exportItemLocationPackageMapper.toEntity(exportItemLocationPackageDTO);
                    exportItemLocationPackageEntity.setGdnCode(gdnEntity.getGdnCode());
                } else {
                    exportItemLocationPackageEntity =
                        exportItemLocationPackageRepository.findByIdAndIsActiveTrue(exportItemLocationPackageDTO.getId());
                    exportItemLocationPackageEntity.setExportPackageQuantity(exportItemLocationPackageDTO.getExportPackageQuantity());
                }
                exportItemLocationPackageRepository.save(exportItemLocationPackageEntity);
            }
        }
    }

    @Transactional
    public ResponseEntity<?> addItemExportListFromAps(ExportItemListRequest exportItemListRequest) throws JsonProcessingException {
        log.info("!!! [WMS] Start addItemExportListFromAps");

        // Log dữ liệu đầu vào để trace nếu có lỗi
        log.info(
            "!!! [WMS] exportItemListRequest - productList: {}",
            exportItemListRequest.getProductList()
        );
        log.info(
            "!!! [WMS] exportItemListRequest - materialList: {}",
            exportItemListRequest.getMaterialList()
        );

        // Kiểm tra đầu vào
        if (CollectionUtils.isEmpty(exportItemListRequest.getProductList())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "productList");
        }

        try {
            woProductExportService.createProductList(exportItemListRequest.getProductList());

            if (!CollectionUtils.isEmpty(exportItemListRequest.getMaterialList())) {
                woMaterialExportService.createMaterialList(exportItemListRequest.getMaterialList());
            } else {
                log.warn("!!! [WMS] materialList rỗng, bỏ qua bước createMaterialList");
            }
        } catch (Exception e) {
            log.error(
                "!!! [WMS] Lỗi khi insert danh sách hàng hóa từ APS. Dữ liệu: {}",
                new ObjectMapper().writeValueAsString(exportItemListRequest),
                e
            );
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi xử lý dữ liệu hàng hóa từ APS: " + e.getMessage());
        }

        String woCode = exportItemListRequest.getProductList().get(0).getWoCode();

        //        try {
        //            apsService.callApiApsUpdateWorkOrderExportStatus(woCode, false);
        //            log.info("!!! [WMS] Gọi callApiApsUpdateWorkOrderExportStatus thành công với woCode={}", woCode);
        //        } catch (Exception e) {
        //            log.error("!!! [WMS] Lỗi khi gọi callApiApsUpdateWorkOrderExportStatus với woCode={}: {}", woCode, e.getMessage());
        //            throw e;
        //        }

        //        try {
        //            log.info("!!! [WMS] Gọi callApiApsUpdateWorkOrderExportStatusV2 với woCode={}", woCode);
        //            apsService.callApiApsUpdateWorkOrderExportStatusV2(woCode, false);
        //        } catch (Exception e) {
        //            log.error("!!! [WMS] Lỗi khi gọi callApiApsUpdateWorkOrderExportStatusV2 với woCode={}: {}", woCode, e.getMessage());
        //            throw e;
        //        }

        try {
            log.info("!!! [WMS] Gửi notify đến WebSocket group với woCode={}", woCode);
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_WORK_ORDER_ISSUE, woCode);
        } catch (Exception e) {
            log.warn("!!! [WMS] Không gửi được notify WebSocket: {}", e.getMessage());
        }

        log.info("!!! [WMS] addItemExportListFromAps kết thúc thành công");
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Thêm mới hàng hóa xuất thành công").data(exportItemListRequest));
    }

    public ResponseEntity<?> getStockDetailByPhysicalWarehouse(
        PageFilterInput<StockDTO> filterInput,
        String productCode,
        String locationWarehouseCode
    ) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        filterInput.getFilter().setProductCode(productCode);
        filterInput.getFilter().setLocationWarehouseCode(locationWarehouseCode);
        Page<StockDTO> result = itemExportCustomRepository.findStockExportHistoryByPhysicalWarehouse(filterInput, pageable);
        result
            .getContent()
            .stream()
            .forEach(foo -> {
                if (foo.getExportQuantity() == null) {
                    foo.setExportQuantity(0D);
                }
            });
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<?> getStockDetailByLogicalWarehouse(
        PageFilterInput<StockDTO> filterInput,
        String productCode,
        String warehouseCode
    ) {
        filterInput.getFilter().setProductCode(productCode);
        filterInput.getFilter().setWarehouseCode(warehouseCode);
        Page<StockDTO> result = itemExportCustomRepository.findStockExportHistoryByLogicalWarehouse(filterInput, filterInput.getPageable());
        result
            .getContent()
            .stream()
            .forEach(foo -> {
                if (foo.getExportQuantity() == null) {
                    foo.setExportQuantity(0D);
                }
            });
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    /**
     *
     * @param gdnEntity
     * @param exportPackageList
     */
    //TODO: Cập nhật số lượng tồn
    // Cập nhật số lượng cần xuất kho (material only)
    public void updateItemsQuantityAfterApprovedGdnV3(GdnEntity gdnEntity, List<ExportItemLocationPackageEntity> exportPackageList) {
        for (ExportItemLocationPackageEntity exportPackage : exportPackageList) {
            exportPackage.setPickupQuantity(0);
            if (gdnEntity.getExportType() == Constants.EXPORT_TYPE_MATERIAL) {
                stockService.updateStockAfterApproveGdnMaterialV3(gdnEntity, exportPackage);
                updateItemUnexportQuantityAfterApproveGdn(exportPackage);
            } else {
                stockService.updateStockAfterApproveGdnV3(gdnEntity, exportPackage);
            }
            packageService.updateQuantityAfterAprroveGdn(exportPackage);
        }
        exportItemLocationPackageRepository.saveAll(exportPackageList);
    }

    public void updateItemUnexportQuantityAfterApproveGdn(ExportItemLocationPackageEntity exportPackage) {
        ItemExportEntity itemExportEntity = itemExportRepository.findByIdAndIsActiveTrue(exportPackage.getExportItemId());
        WoMaterialExportEntity materialExportEntity = woMaterialExportRepository.findFirstByProductCodeAndWoCode(
            itemExportEntity.getProductCode(),
            itemExportEntity.getWoCode()
        );
        Double quantity = locationPackageRepository.findQuantityPerPackageByLocationPackage(exportPackage.getLocationPackageId());
        Double itemQuantityInPackage = exportPackage.getExportPackageQuantity() * quantity;
        itemExportEntity.setUnexportedQuantity(itemExportEntity.getUnexportedQuantity() - itemQuantityInPackage);
        materialExportEntity.setUnexportedQuantity(materialExportEntity.getUnexportedQuantity() - itemQuantityInPackage);
        itemExportRepository.save(itemExportEntity);
        woMaterialExportRepository.save(materialExportEntity);
    }
}
