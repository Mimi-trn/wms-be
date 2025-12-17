package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.GdnCustomRepository;
import com.facenet.wms.repository.custom.ItemExportCustomRepository;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.*;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.GdnResponseV2;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.*;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import com.querydsl.jpa.impl.JPAQuery;
import io.undertow.server.handlers.form.MultiPartParserDefinition;
import jakarta.persistence.EntityManager;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import lombok.Synchronized;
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
import org.springframework.web.multipart.MultipartFile;

@Service
public class GdnService {

    private static final Logger logger = LoggerFactory.getLogger(GdnService.class);

    @Autowired
    private GdnRepository gdnRepository;

    @Autowired
    private ItemExportRepository itemExportRepository;

    @Autowired
    private GdnCustomRepository gdnCustomRepository;

    @Autowired
    private ExportRequestRepository exportRequestRepository;

    @Autowired
    private GdnMapper gdnMapper;

    @Autowired
    private ItemExportMapper itemExportMapper;

    @Autowired
    private ItemExportService itemExportService;

    @Autowired
    private WoService woService;

    @Autowired
    private ProductOrderDetailService productOrderDetailService;

    @Autowired
    private ProductOrderService productOrderService;

    @Autowired
    private WoProductExportRepository woProductExportRepository;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private ExportItemLocationPackageMapper exportItemLocationPackageMapper;

    @Autowired
    private ExportItemLocationPackageRepository exportItemLocationPackageRepository;

    @Autowired
    private ItemExportCustomRepository itemExportCustomRepository;

    @Autowired
    private ExportRequestService exportRequestService;

    @Autowired
    private APSService apsService;

    @Autowired
    private FileDataService fileDataService;

    @Autowired
    MailService mailService;

    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;

    @Autowired
    private LocationExportItemRepository locationExportItemRepository;

    @Autowired
    private WoMaterialExportService woMaterialExportService;

    @Autowired
    private BusinessLogService businessLogService;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private ImportRequestExceptionService importRequestExceptionService;

    @Autowired
    LocationRepository locationRepository;

    @Autowired
    ImportRequestRepository importRequestRepository;

    @Autowired
    GrnEntityMapper grnEntityMapper;

    @Autowired
    GrnRepository grnRepository;

    @Autowired
    ItemMapper itemMapper;

    @Autowired
    ItemService itemService;

    @Autowired
    ItemRepository itemRepository;

    @Autowired
    EntityManager entityManager;

    @Autowired
    private StockLocationRepository stockLocationRepository;

    @Autowired
    private StockReportEntityRepository stockReportEntityRepository;

    @Autowired
    private ItemGroupRepository itemGroupRepository;

    public ResponseEntity<?> getAllGdn(PageFilterInput<GdnDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<GdnDTO> result = gdnCustomRepository.getAll(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<GdnDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<?> getGdnDetailV2(String gdnCode) {
        if (StringUtils.isEmpty(gdnCode)) {
            return ResponseEntity.ok(new CommonResponse<>().result("400", "Gdn code can not be empty", false));
        }

        GdnDTO gdnDTO = gdnCustomRepository.getGdnDetail(gdnCode);
        if (gdnDTO == null) {
            return ResponseEntity.ok(new CommonResponse<>().result("404", "This Gdn does not exists", false));
        }

        List<ItemExportDTO> listItem = itemExportCustomRepository.getAllItemByGdnCodeV2(gdnCode);

        if (!listItem.isEmpty()) {
            QLocationExportItemEntity qLocation = QLocationExportItemEntity.locationExportItemEntity;
            JPAQuery<LocationExportItemDTO> query = new JPAQuery<>(entityManager);

            List<LocationExportItemDTO> allLocations = query
                .select(new QLocationExportItemDTO(
                    qLocation.id,
                    qLocation.exportItemId,
                    qLocation.warehouseCode,
                    qLocation.locationCode,
                    qLocation.locationName,
                    qLocation.itemQuantity,
                    qLocation.packageQuantity
                ))
                .from(qLocation)
                .where(qLocation.gdnCode.eq(gdnCode))
                .fetch();

            // group theo exportItemId
            Map<Integer, List<LocationExportItemDTO>> locationMap = allLocations.stream()
                .collect(Collectors.groupingBy(LocationExportItemDTO::getExportItemId));

            // set vào từng item
            for (ItemExportDTO itemExportDTO : listItem) {
                itemExportDTO.setLocationList(locationMap.getOrDefault(itemExportDTO.getId(), new ArrayList<>()));
            }
        }

        return ResponseEntity.ok(new CommonResponse<>()
            .success()
            .data(new GdnResponseV2(gdnDTO, listItem)));
    }


    /**
     * @param textInput
     * @return
     */
    //TODO: Bổ sung update
    // Nếu không có file => status = unsigned : signed DONE
    // Mks: Nếu là xksx, gọi api đổi trạng thái lệnh sản xuất DONE
    // Mkv: Nếu là xksx, gọi api đổi trạng thái dnl
    //
    //TODO DONE
    @Transactional
    public ResponseEntity<?> createGdnV3(GdnRequestV2 textInput, List<MultipartFile> fileInput) throws IOException {
        if (!textInput.isValid()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Item list, export type, warehouse code cannot be empty"));
        }
        if (StringUtils.isEmpty(textInput.getGdnDTO().getExportRequestCode())) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "export request code can not be empty", false));
        }
        if (textInput.getListItem().size() == 0) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "must insert at list 1 item", false));
        }

        //Lưu Gdn từ DTO truyền vào và sinh mã phiếu
        GdnEntity gdnEntity;
        gdnEntity = gdnMapper.toEntity(textInput.getGdnDTO());
        gdnEntity.setGdnCode(
            "PX" + String.format("%07d", (gdnRepository.count() > 0 ? gdnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
        );

        // Chạy luồng cập nhật mã kho cho yêu cầu nhập kho SAP nếu phiếu nhập kho này đồng bộ từ SAP về
        if (textInput.getGdnDTO() != null) {
            GdnDTO gdnDTO = textInput.getGdnDTO();
            if (
                gdnDTO.getWarehouseCode() != null &&
                    gdnDTO.getWarehouseCode() != null &&
                    gdnDTO.getExportRequestCode().trim().toUpperCase().contains("SAP")
            ) {
                logger.info("Running into update warehouse code of SAP export request!");

                Optional<ExportRequestEntity> exportRequestOptional = exportRequestRepository.findByExportRequestCodeAndIsActive(
                    gdnDTO.getExportRequestCode().trim(),
                    true
                );

                if (exportRequestOptional.isPresent()) {
                    ExportRequestEntity exportRequest = exportRequestOptional.get();
                    exportRequest.setWarehouseCode(gdnDTO.getWarehouseCode());
                    exportRequestRepository.save(exportRequest);
                    logger.info("Update warehouse code of SAP import export successfully!");
                }
            }
        }

        //Lưu danh sách kiện xuất
        for (ExportItemLocationPackageDTO exportItemLocationPackageDTO : textInput.getListItem()) {
            exportItemLocationPackageDTO.setGdnCode(gdnEntity.getGdnCode()); //Gán mã phiếu vào kiện
        }
        List<ExportItemLocationPackageEntity> exportPackageList = exportItemLocationPackageRepository.saveAll(
            exportItemLocationPackageMapper.toEntity(textInput.getListItem())
        );
        //
        /**
         * Lướt qua danh sách vị trí hàng hóa đầu vào
         * Lấy ra tất cả kiện có mã hàng hóa và vị trí khớp với giá trị truyền vào
         * Với mỗi kiện, tạo một bản ghi map giữa kiện và hàng yêu cầu xuất
         */
        //Sau khi tạo, kiểm tra có file không
        //Nếu có, gdn status = 2 (đã có biên bản), không thì = 1 (chưa có biên bản)
        if (fileInput != null) {
            try {
                gdnEntity.setStatus(Constants.GDN_STATUS_SIGNED);
                fileDataService.uploadMultipleFileGrnCode(gdnEntity.getGdnCode(), fileInput, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        } else {
            gdnEntity.setStatus(Constants.GDN_STATUS_UNSIGNED);
        }
        itemExportService.updateItemsQuantityAfterApprovedGdnV3(gdnEntity, exportPackageList);
        //Kiểm tra số lương xuất, nếu đủ thì đổi trạng thái không cho tạo xuất kho sản xuất nữa
        woMaterialExportService.checkIfWorkOrderMaterialFinishExport(gdnEntity.getWoCode());

        gdnEntity.setExportStatus(Constants.GDN_UNIMPORTED);
        gdnEntity.setExportAt(Instant.now());
        gdnRepository.save(gdnEntity);
        mailService.sendMailWhenHaveNewGdn(
            emailConfigurationRepository.findById(9).orElse(null),
            gdnEntity.getGdnCode(),
            mailService.link + "/export/list-GDN/" + gdnEntity.getGdnCode()
        );
        switch (gdnEntity.getExportType()) {
            case Constants.EXPORT_TYPE_MATERIAL -> webSocketService.sendNotifyToGroupV2(
                NotificationEnum.WMS_GDN_CREATE_MATERIAL,
                gdnEntity.getGdnCode()
            );
            case Constants.EXPORT_TYPE_PRODUCT -> webSocketService.sendNotifyToGroupV2(
                NotificationEnum.WMS_GDN_CREATE_PRODUCT,
                gdnEntity.getGdnCode()
            );
            case Constants.EXPORT_TYPE_OTHER -> webSocketService.sendNotifyToGroupV2(
                NotificationEnum.WMS_GDN_CREATE_OTHER,
                gdnEntity.getGdnCode()
            );
            default -> throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.importType");
        }

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.GDN.CREATE_SUCCESS));
    }

    @Transactional
    @Synchronized
    public ResponseEntity<?> createGdnV4(GdnRequestV2 textInput, List<MultipartFile> fileInput) throws IOException {
        if (!textInput.isValid()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Item list, export type, warehouse code cannot be empty"));
        }

        if (StringUtils.isEmpty(textInput.getGdnDTO().getExportRequestCode())) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "export request code can not be empty", false));
        }
        if (StringUtils.isEmpty(textInput.getGdnDTO().getProductType())) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result(null, "Thiếu thông tin loại sản xuất", false));
        }
        if (textInput.getListItem().size() == 0) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "must insert at list 1 item", false));
        }
        if (textInput.getGdnDTO().getStatus() == 4) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().result("400", "Yêu cầu đã đóng", false));
        }

        //Lưu Gdn từ DTO truyền vào và sinh mã phiếu
        GdnEntity gdnEntity;
        gdnEntity = gdnMapper.toEntity(textInput.getGdnDTO());
        gdnEntity.setGdnCode(
            "PX-FCIM-" + String.format("%07d", (gdnRepository.count() > 0 ? gdnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
        );
        gdnEntity.setDocDate(Instant.now());
        gdnRepository.save(gdnEntity);
        // Chạy luồng cập nhật mã kho cho yêu cầu nhập kho SAP nếu phiếu nhập kho này đồng bộ từ SAP về
        if (textInput.getGdnDTO() != null) {
            GdnDTO gdnDTO = textInput.getGdnDTO();
            if (
                gdnDTO.getWarehouseCode() != null &&
                    gdnDTO.getWarehouseCode() != null &&
                    gdnDTO.getExportRequestCode().trim().toUpperCase().contains("SAP")
            ) {
                logger.info("Running into update warehouse code of SAP export request!");

                Optional<ExportRequestEntity> exportRequestOptional = exportRequestRepository.findByExportRequestCodeAndIsActive(
                    gdnDTO.getExportRequestCode().trim(),
                    true
                );

                if (exportRequestOptional.isPresent()) {
                    ExportRequestEntity exportRequest = exportRequestOptional.get();
                    exportRequest.setWarehouseCode(gdnDTO.getWarehouseCode());
                    exportRequestRepository.save(exportRequest);
                    logger.info("Update warehouse code of SAP import export successfully!");
                }
            }
        }

        List<ItemExportEntity> startItem = itemExportRepository.findAllByExportRequestCodeAndIsActiveTrue(
            textInput.getGdnDTO().getExportRequestCode()
        );

        List<ItemExportEntity> exportItemEntities = new ArrayList<>();

        for (ExportItemLocationPackageDTO itemDTO : textInput.getListItem()) {
            ItemExportEntity exportItemEntity = new ItemExportEntity();
            exportItemEntity.setGdnCode(gdnEntity.getGdnCode());
            exportItemEntity.setItemCode(itemDTO.getItemCode());
            exportItemEntity.setItemName(itemDTO.getItemName());
            exportItemEntity.setWarehouseCode(itemDTO.getWarehouseCode());
            exportItemEntity.setRequestQuantity(itemDTO.getRequestQuantity());
            exportItemEntity.setUnexportedQuantity(itemDTO.getRequestQuantity() - itemDTO.getActualQuantity());
            exportItemEntity.setActualQuantity(itemDTO.getActualQuantity());
            exportItemEntity.setIssuedQuantity(itemDTO.getIssuedQuantity() + itemDTO.getActualQuantity());
            exportItemEntity.setUom(itemDTO.getUom());
            exportItemEntity.setExportDate(Instant.now());
            exportItemEntities.add(exportItemEntity);

            ItemExportEntity itemExportOrigin = itemExportRepository.findAllByExportRequestCodeAndGdnCodeNullAndItemCodeAndIsActiveTrue(
                textInput.getGdnDTO().getExportRequestCode(),
                itemDTO.getItemCode()
            );
            itemExportOrigin.setIssuedQuantity(itemExportOrigin.getIssuedQuantity() + itemDTO.getActualQuantity());
            if (itemExportOrigin.getUnexportedQuantity() - itemDTO.getActualQuantity() < 0.0) {
                itemExportOrigin.setUnexportedQuantity(0.0);
            }
            else {
                itemExportOrigin.setUnexportedQuantity(itemExportOrigin.getUnexportedQuantity() - itemDTO.getActualQuantity());
            }
            itemExportRepository.save(itemExportOrigin);

            // check dong yeu cau xuat kho
            List<ItemExportEntity> items = itemExportRepository.findAllByExportRequestCodeAndGdnCodeNullAndIsActiveTrue(textInput.getGdnDTO().getExportRequestCode());
            ExportRequestEntity exportRequest = exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(
                textInput.getGdnDTO().getExportRequestCode()
            );
            int check = 0;
            for (ItemExportEntity itemExportEntity : items) {
                if (itemExportEntity.getUnexportedQuantity() == 0.0) {
                    check += 1;
                    if (check == items.size()) {
                        // hoàn thành xuất
                        exportRequest.setStatus(4);
                        exportRequestRepository.save(exportRequest);
                    }

                } else {
                    // chưa dóng yêu cầu
                    exportRequest.setStatus(3);
                    exportRequestRepository.save(exportRequest);
                }
            }
        }

        List<ItemExportEntity> savedExportItems = itemExportRepository.saveAll(exportItemEntities);

        for (int i = 0; i < savedExportItems.size(); i++) {
            ItemExportEntity savedItem = savedExportItems.get(i);
            ExportItemLocationPackageDTO itemDTO = textInput.getListItem().get(i);

            if (itemDTO.getLocationList() != null && !itemDTO.getLocationList().isEmpty()) {
                for (LocationExportItemDTO locationDTO : itemDTO.getLocationList()) {
                    LocationExportItemEntity locationEntity = new LocationExportItemEntity();
                    locationEntity.setGdnCode(gdnEntity.getGdnCode());
                    locationEntity.setExportItemId(savedItem.getId());
                    locationEntity.setWarehouseCode(locationDTO.getWarehouseCode());
                    locationEntity.setLocationCode(locationDTO.getLocationCode());
                    locationEntity.setLocationName(locationDTO.getLocationName());
                    locationEntity.setItemQuantity(locationDTO.getItemQuantity());
                    locationEntity.setPackageQuantity(locationDTO.getPackageQuantity());

                    locationExportItemRepository.save(locationEntity);

                    // tác động tồn vào bảng wms_stock_location
                    Optional<StockLocationEntity> stockLocationEntity = stockLocationRepository.findByLocationCodeAndItemCodeAndIsActiveTrue(locationDTO.getLocationCode(), savedItem.getItemCode());
                    if (stockLocationEntity != null) {
                        StockLocationEntity stockLocation = stockLocationEntity.get();
                        stockLocation.setStockLocationQuantity(stockLocation.getStockLocationQuantity() - (locationDTO.getItemQuantity() * locationDTO.getPackageQuantity().doubleValue()));
                        stockLocationRepository.save(stockLocation);
                    } else {
                        StockLocationEntity newStockLocation = new StockLocationEntity();
                        newStockLocation.setItemCode(savedItem.getItemCode());
                        newStockLocation.setItemName(savedItem.getItemName());
                        newStockLocation.setLocationName(locationDTO.getLocationName());
                        newStockLocation.setLocationCode(locationDTO.getLocationCode());
                        newStockLocation.setUom(savedItem.getUom());
                        newStockLocation.setWarehouseCode(savedItem.getWarehouseCode());
                        newStockLocation.setStockLocationQuantity(locationDTO.getItemQuantity() * locationDTO.getPackageQuantity().doubleValue());
                        stockLocationRepository.save(newStockLocation);
                    }

                    // tác động tồn vào bảng wms_stock_report
                    ItemGroupEntity itemGroupEntity = itemGroupRepository.findByItemCode(savedItem.getItemCode());
                    StockReportEntity stockReportEntity = new StockReportEntity();
                    stockReportEntity.setDocDate(Instant.now());
                    stockReportEntity.setInQuantity(0.0);
                    stockReportEntity.setItemCode(savedItem.getItemCode());
                    stockReportEntity.setItemName(savedItem.getItemName());
                    stockReportEntity.setOutQuantity(locationDTO.getItemQuantity() * locationDTO.getPackageQuantity().doubleValue());
                    stockReportEntity.setWarehouseCode(savedItem.getWarehouseCode());
                    stockReportEntity.setItemGroupId(itemGroupEntity.getItemGroupId());
                    stockReportEntity.setItemGroupName(itemGroupEntity.getItemGroupName());

                    stockReportEntityRepository.save(stockReportEntity);

                }
            }
        }

        //Sau khi tạo, kiểm tra có file không
        //Nếu có, gdn status = 2 (đã có biên bản), không thì = 1 (chưa có biên bản)
        if (fileInput != null) {
            try {
                gdnEntity.setStatus(Constants.GDN_STATUS_SIGNED);
                fileDataService.uploadMultipleFileGrnCode(gdnEntity.getGdnCode(), fileInput, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        } else {
            gdnEntity.setStatus(Constants.GDN_STATUS_UNSIGNED);
        }

        // Luồng nhập kho nếu loại xuất kho là chuyển về kho sản xuất
        String importRequestCode = "CK" + gdnEntity.getGdnCode();

        if (textInput.getGdnDTO().getExportType().equals("IN")) {
            List<ItemDTO> itemList = new ArrayList<>();
            textInput
                .getListItem()
                .forEach(e -> {
                    ItemDTO itemDTO = new ItemDTO();
                    itemDTO.setImportRequestCode(importRequestCode);
                    itemDTO.setActualQuantity(e.getExportItemQuantity());
                    itemDTO.setItemName(e.getProductName());
                    itemDTO.setUom(e.getUom());
                    itemDTO.setRequestQuantity(e.getExportItemQuantity());
                    itemDTO.setProductCode(e.getProductCode());
                    itemDTO.setDescription(e.getItemDescription());
                    itemDTO.setOpenQuantity((double) 0);

                    List<PackageDTO> packageDTOList = new ArrayList<>();

                    itemList.add(itemDTO);
                });

            // Tạo yêu cầu nhập kho
            IqcRequest request = new IqcRequest();
            WmsImportRequestDTO wmsImportRequestDTO = new WmsImportRequestDTO();
            wmsImportRequestDTO.setImportType(Constants.IMPORT_TYPE_OTHER);
            wmsImportRequestDTO.setWarehouseCode("K0000");

            request.setImportRequestDTO(wmsImportRequestDTO);
            request.setListItem(itemList);

            ImportRequestEntity importRequestEntity = importRequestExceptionService.createOrUpdateImportRequestForGdn(
                request,
                importRequestCode
            );

            importRequestEntity.setImportRequestCode(importRequestCode);
            importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_COMPLETE);
            importRequestEntity.setWarehouseCode("K0000");
            importRequestEntity.setImportType(Constants.IMPORT_TYPE_OTHER);

            importRequestRepository.save(importRequestEntity);

            entityManager.flush();
            // Tạo mới phiếu nhập kho
            GrnDTO grnDTO = new GrnDTO();
            grnDTO.setImportRequestCode(importRequestCode);
            grnDTO.setWarehouseCode("K0000");
            grnDTO.setWoCode(gdnEntity.getWoCode());
            grnDTO.setImportType(Constants.IMPORT_TYPE_OTHER);
            grnDTO.setImportStatus(Constants.GRN_IMPORTED);

            GrnEntity grnEntity = grnEntityMapper.toEntity(grnDTO);
            grnEntity.setGrnCode(
                "PN-FCIM-" + String.format("%07d", (grnRepository.count() > 0 ? grnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
            );

            grnEntity.setImportAt(Instant.now());
            grnEntity.setStatus(Constants.GRN_IMPORTED);
            grnRepository.save(grnEntity);

            List<ItemEntity> listItem = itemRepository.findAllByImportRequestCodeAndIsActiveTrue(importRequestCode);
            List<ItemDTO> listItemDTO = itemMapper.toDto(listItem);

            listItemDTO.forEach(e -> {
                List<PackageDTO> packageDTOList = new ArrayList<>();
                PackageDTO packageDTO = new PackageDTO();
                packageDTO.setItemQuantity(e.getActualQuantity());
                packageDTO.setPackageQuantity(1);
                packageDTOList.add(packageDTO);
                LocationEntity locationEntity = locationRepository.findByLocationCodeIgnoreCaseAndIsActiveTrue("VT00");
                List<LocationPackageDTO> locationPackageDTOList = new ArrayList<>();
                LocationPackageDTO locationPackageDTO = new LocationPackageDTO();
                locationPackageDTO.setLocationId(locationEntity.getId());
                locationPackageDTO.setPackageQuantity(1);
                locationPackageDTOList.add(locationPackageDTO);
                e.setListPackage(packageDTOList);
            });
            itemService.updateListItemByGrnCodeV2(grnEntity, listItemDTO);
        }

        gdnEntity.setExportStatus(Constants.GDN_UNIMPORTED);
        gdnEntity.setExportAt(Instant.now());

        gdnRepository.save(gdnEntity);

        switch (gdnEntity.getExportType()) {
            case Constants.EXPORT_TYPE_MATERIAL -> webSocketService.sendNotifyToGroupV2(
                NotificationEnum.WMS_GDN_CREATE_MATERIAL,
                gdnEntity.getGdnCode()
            );
            case Constants.EXPORT_TYPE_PRODUCT -> webSocketService.sendNotifyToGroupV2(
                NotificationEnum.WMS_GDN_CREATE_PRODUCT,
                gdnEntity.getGdnCode()
            );
            case Constants.EXPORT_TYPE_OTHER -> webSocketService.sendNotifyToGroupV2(
                NotificationEnum.WMS_GDN_CREATE_OTHER,
                gdnEntity.getGdnCode()
            );
            default -> throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.importType");
        }

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.GDN.CREATE_SUCCESS));
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(GdnEntity gdnEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : gdnEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(gdnEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(gdnEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    //TODO DONE
    @Transactional
    public ResponseEntity<?> createGdnDraftV2(GdnRequestV2 textInput) {
        GdnEntity gdnEntity;
        gdnEntity = gdnMapper.toEntity(textInput.getGdnDTO());
        gdnEntity.setGdnCode(
            "PX" + String.format("%07d", (gdnRepository.count() > 0 ? gdnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
        );

        // Chạy luồng cập nhật mã kho cho yêu cầu nhập kho SAP nếu phiếu nhập kho này đồng bộ từ SAP về
        if (textInput.getGdnDTO() != null) {
            GdnDTO gdnDTO = textInput.getGdnDTO();
            if (
                gdnDTO.getWarehouseCode() != null &&
                    gdnDTO.getWarehouseCode() != null &&
                    gdnDTO.getExportRequestCode().trim().toUpperCase().contains("SAP")
            ) {
                logger.info("Running into update warehouse code of SAP export request!");

                Optional<ExportRequestEntity> exportRequestOptional = exportRequestRepository.findByExportRequestCodeAndIsActive(
                    gdnDTO.getExportRequestCode().trim(),
                    true
                );

                if (exportRequestOptional.isPresent()) {
                    ExportRequestEntity exportRequest = exportRequestOptional.get();
                    exportRequest.setWarehouseCode(gdnDTO.getWarehouseCode());
                    exportRequestRepository.save(exportRequest);
                    logger.info("Update warehouse code of SAP import export successfully!");
                }
            }
        }

        for (ExportItemLocationPackageDTO exportItemLocationPackageDTO : textInput.getListItem()) {
            exportItemLocationPackageDTO.setGdnCode(gdnEntity.getGdnCode());
        }
        exportItemLocationPackageRepository.saveAll(exportItemLocationPackageMapper.toEntity(textInput.getListItem()));
        /**
         * Lướt qua danh sách vị trí hàng hóa đầu vào
         * Lấy ra tất cả kiện có mã hàng hóa và vị trí khớp với giá trị truyền vào
         * Với mỗi kiện, tạo một bản ghi map giữa kiện và hàng yêu cầu xuất
         */
        ExportRequestEntity exportRequestEntity = exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(
            gdnEntity.getExportRequestCode()
        );
        // Kiểm tra null trước khi lưu
        if (exportRequestEntity != null) {
            exportRequestRepository.save(exportRequestEntity);
        }
        gdnRepository.save(gdnEntity);
        businessLogService.insertInsertionLog(
            Constants.FUNCTION.REQUEST_IMPORT_WAREHOUSE,
            toDetailLog(gdnMapper.toEntity(textInput.getGdnDTO()))
        );
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Tạo phiếu nháp thành công"));
    }

    //TODO DONE
    @Transactional
    public ResponseEntity<?> updateGdnV2(String gdnCode, List<MultipartFile> fileInput) throws IOException {
        GdnEntity gdnEntity = gdnRepository.findByGdnCodeAndIsActiveTrue(gdnCode);
        GdnEntity gdnEntity1 = gdnEntity;
        if (gdnEntity == null) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Phiếu không tồn tại", false));
        }
        if (fileInput != null) {
            try {
                gdnEntity.setStatus(Constants.GDN_STATUS_SIGNED);
                fileDataService.uploadMultipleFileGrnCode(gdnEntity.getGdnCode(), fileInput, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        } else {
            gdnEntity.setStatus(Constants.GDN_STATUS_UNSIGNED);
        }
        gdnRepository.save(gdnEntity);
        businessLogService.insertUpdateLog(
            Constants.FUNCTION.REQUEST_IMPORT_WAREHOUSE,
            businessLogService.toUpdateLogDetail(gdnEntity1, gdnEntity)
        );
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Cập nhật phiếu thành công"));
    }

    //TODO DONE
    @Transactional
    public ResponseEntity<?> updateGdnDraftV2(GdnResponseV2 textInput) {
        GdnEntity gdnEntity;
        if (gdnRepository.findByGdnCodeAndIsActiveTrue(textInput.getGdnDTO().getGdnCode()) == null) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Phiếu không tồn tại", false));
        }
        gdnEntity = gdnRepository.findByGdnCodeAndIsActiveTrue(textInput.getGdnDTO().getGdnCode());
        gdnMapper.updateFromDTO(gdnEntity, textInput.getGdnDTO());
        for (ItemExportDTO itemExportDTO : textInput.getItemList()) {
            itemExportService.updateItemsByGdnV2(itemExportDTO.getId(), gdnEntity, itemExportDTO.getExportPackageList());
        }
        /**
         * Lướt qua danh sách vị trí hàng hóa đầu vào
         * Lấy ra tất cả kiện có mã hàng hóa và vị trí khớp với giá trị truyền vào
         * Với mỗi kiện, tạo một bản ghi map giữa kiện và hàng yêu cầu xuất
         */
        ExportRequestEntity exportRequestEntity = exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(
            gdnEntity.getExportRequestCode()
        );
        exportRequestRepository.save(exportRequestEntity);
        gdnRepository.save(gdnEntity);
        businessLogService.insertUpdateLog(
            Constants.FUNCTION.REQUEST_IMPORT_WAREHOUSE,
            businessLogService.toUpdateLogDetail(gdnEntity, gdnMapper.toEntity(textInput.getGdnDTO()))
        );
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Cập nhật phiếu nháp thành công"));
    }

    /**
     * Xác nhận đã lấy hàng
     * Dùng khi cần cập nhật lấy hàng không qua mobile
     * Cập nhật tất cả số lượng hàng của kiện thành đã lấy hàng
     *
     * @param gdnCode Mã phiếu giao hàng (Mã phiếu xuất)
     * @return Response nội dung báo thành công
     */
    public ResponseEntity<?> updateExportStatus(String gdnCode) {
        String username = SecurityUtils.getCurrentUserLogin().get();
        GdnEntity gdnEntity = gdnRepository.findByGdnCodeAndIsActiveTrue(gdnCode);
        GdnEntity gdn = gdnEntity;
        if (gdnEntity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse().message("không tồn tại phiếu xuất kho"));
        }
        //TODO query tất cả kiện xuất theo phiếu
        List<ExportItemLocationPackageEntity> exportItemLocationPackageList =
            exportItemLocationPackageRepository.findAllByGdnCodeAndIsActiveTrue(gdnCode);
        gdnEntity.setExportStatus(Constants.GDN_IMPORTED);
        gdnEntity.setApproverName(username);
        //Sau khi đã nhận hàng, đổi trạng thái wo
//        apsService.callApiApsUpdateWorkOrderStatus(gdnEntity.getWoCode(), Constants.WORK_ORDER.STATUS_MATERIAL_RECEIVED);
        //        woMaterialExportService.checkIfWorkOrderMaterialFinishExport(gdnEntity.getWoCode());
        exportItemLocationPackageRepository.saveAll(exportItemLocationPackageList);
        gdnRepository.save(gdnEntity);
        businessLogService.insertUpdateLog(Constants.FUNCTION.LIST_REQUEST_PICKUP, businessLogService.toUpdateLogDetail(gdn, gdnEntity));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.GDN.PICKUP_COMPLETE));
    }
}
