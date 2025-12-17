package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.GrnCustomRepository;
import com.facenet.wms.repository.custom.PackageCustomRepository;
import com.facenet.wms.security.SecurityUtils;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.GrnRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.*;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.GrnEntityMapper;
import com.facenet.wms.service.mapper.ItemMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import io.undertow.server.handlers.form.MultiPartParserDefinition;
import jakarta.persistence.EntityManager;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
public class GrnService {

    private static final Logger logger = LoggerFactory.getLogger(GrnService.class);

    @Autowired
    private GrnRepository grnRepository;

    @Autowired
    private GrnCustomRepository grnCustomRepository;

    @Autowired
    private GrnEntityMapper grnEntityMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemService itemService;

    @Autowired
    private ImportRequestService importRequestService;

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    private QMSService qmsService;

    @Autowired
    private FileDataService fileDataService;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private ConsignmentContractRepository consignmentContractRepository;

    @Autowired
    MailService mailService;

    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;

    @Autowired
    private BusinessLogService businessLogService;

    @Autowired
    private PackageCustomRepository packageCustomRepository;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private ItemGroupRepository itemGroupRepository;

    @Autowired
    private StockLocationRepository stockLocationRepository;

    @Autowired
    private StockReportEntityRepository stockReportEntityRepository;

    @Autowired
    private APSService apsService;

    public GrnService() {
    }

    /**
     * Xem chi tiết phiếu nhập kho
     *
     * @param grnCode
     * @return
     */
    public ResponseEntity<CommonResponse> getGrnDetailV2(String grnCode) {
        if (grnCode == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse().message("Missing input data"));
        }
        GrnEntity grnEntity = grnRepository.findByGrnCode(grnCode);
        if (grnEntity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse().isOk(false).message("Grn not exist"));
        }
        GrnDTO grnDTO = grnCustomRepository.getDetail(grnCode);
        List<ItemDTO> itemList = itemMapper.toDto(itemRepository.findAllByGrnCodeAndIsActiveTrue(grnDTO.getGrnCode()));
        List<PackageDTO> listPackage;
        for (ItemDTO itemDTO : itemList) {
            listPackage = packageCustomRepository.getListByGrnCodeAndItemId(grnCode, itemDTO.getId());
            itemDTO.setListPackage(listPackage);
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success().data(new GrnRequest(grnDTO, itemList)));
    }

    public ResponseEntity<CommonResponse> getAllGrn(PageFilterInput<GrnDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<GrnDTO> result = grnCustomRepository.getAll(filterInput, pageable);
        result
            .getContent()
            .forEach(foo -> {
                if (foo.getImportType() != null && foo.getImportType().equals(Constants.IMPORT_TYPE_PURCHASE)) {
                    List<String> supplierList = itemRepository.findAllSupplierByGrnCode(foo.getGrnCode());
                    foo.setSupplier(String.join(", ", supplierList));
                }
            });
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<GrnDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<CommonResponse> getPendingGrnList(PageFilterInput<GrnDTO> filterInput) {
        if (filterInput.getPageSize() == null || filterInput.getPageIndex() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Missing input data"));
        }
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<GrnEntity> resultEntity = grnRepository.getAllByStatus(filterInput, pageable);
        List<GrnDTO> resultList = grnEntityMapper.toDto(resultEntity.getContent());
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<GrnDTO>>(resultEntity.getTotalElements()).success().data(resultList));
    }

    /**
     * @param grnRequest
     * @return
     */
    //TODO: kiểm tra số lượng kiện vượt quá số lượng hàng hóa thực nhập ? DONE
    // kiểm tra số lượng kiện tại vị trí vượt quá số lượng kiện ? DONE
    // Lưu kiện vào db, lấy id DONE
    // lưu vị trí kiện với id đã lấy DONE
    // Lưu biên bản xác nhận (nếu có) DONE
    // Cập nhật hàng tồn kho DONE
    // Cập nhật số lượng chờ nhập kho của yêu cầu DONE
    // Kiểm tra đóng yêu cầu được chưa DONE
    // Kiểm tra đóng hợp đồng, po, wo được chưa (po đã đóng, còn hdkg và xử lý wo)
    // Hiển thị số lượng tồn theo hàng hóa phân theo phiếu DONE
    // Thêm ngày nhập kho DONE

    //TODO DONE
    @Transactional
    public ResponseEntity<CommonResponse> createOrUpdateGrnV2(GrnRequest grnRequest, List<MultipartFile> fileInput) throws IOException {
        //check if null exists among required fields
        if (!grnRequest.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().message("Missing input data"));
        }
        //Nếu điền importRequestCode, kiểm tra trạng thái có = "Chờ xử lý" hoặc "Chờ nhập kho"
        if (
            importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 5).isEmpty() &&
                importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 6).isEmpty() &&
                importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 9).isEmpty() &&
                importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 10).isEmpty()
        ) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Yêu cầu nhập kho không hợp lệ"));
        }
        Double totalItemInPackage;
        Integer totalLocationPackage;
        for (ItemDTO item : grnRequest.getListItem()) {
            if (item.getActualQuantity() == null) {
                return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new CommonResponse<>().result("400", "ActualQuantity can not be empty", false));
            } else {
                if (item.getActualQuantity() <= 0) {
                    return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(new CommonResponse<>().result("400", "ActualQuantity must bigger than 0", false));
                }
            }
            totalItemInPackage = 0D;
            for (PackageDTO packageDTO : item.getListPackage()) {
                totalLocationPackage = 0;
                totalItemInPackage += (packageDTO.getItemQuantity() * packageDTO.getPackageQuantity());
                totalLocationPackage += packageDTO.getPackageQuantity();
                if (!totalLocationPackage.equals(packageDTO.getPackageQuantity())) {
                    System.err.println("totalLocationPackage: " + totalLocationPackage);
                    return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(new CommonResponse<>().result("400", "Tổng kiện hàng gán vị trí chưa đúng số lượng kiện", false));
                }
            }
            if (!totalItemInPackage.equals(item.getActualQuantity())) {
                System.err.println("item.getActualQuantity(): " + item.getActualQuantity());
                System.err.println("totalItemInPackage: " + totalItemInPackage);
                return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new CommonResponse<>().result("400", "Tổng số hàng trong kiện chưa đúng số lượng thực nhập", false));
            }
        }
        GrnEntity grnEntity;
        String message;
        //Nếu phiếu chưa tồn tại
        if (StringUtils.isEmpty(grnRequest.getGrnDTO().getGrnCode())) {
            grnEntity = grnEntityMapper.toEntity(grnRequest.getGrnDTO());
            grnEntity.setGrnCode(
                "PN-FCIM-" + String.format("%07d", (grnRepository.count() > 0 ? grnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
            );
            mailService.sendMailWhenHaveNewGrn(
                emailConfigurationRepository.findById(4).orElse(null),
                grnEntity.getGrnCode(),
                mailService.link + "/manage-warehouse-receipt/good-receipt-note/view-GRN/" + grnEntity.getGrnCode()
            );
            itemService.updateListItemByGrnCodeV2(grnEntity, grnRequest.getListItem());
            grnEntity.setImportStatus(Constants.GRN_UNIMPORTED);
            grnEntity.setImportAt(Instant.now());
        } else { //nếu phiếu đã tồn tại => chỉ cập nhật file
            grnEntity = grnRepository.findByGrnCode(grnRequest.getGrnDTO().getGrnCode());
            grnEntityMapper.updateFromDTO(grnEntity, grnRequest.getGrnDTO());
        }
        //Kiểm tra có phải lần đầu gửi duyệt, nếu đúng thì bắn thông báo
        if (
            StringUtils.isEmpty(grnRequest.getGrnDTO().getGrnCode()) || grnEntity.getStatus().equals(Constants.IMPORT_REQUEST.STATUS_DRAFT)
        ) {
            switch (grnEntity.getImportType()) {
                case Constants.IMPORT_TYPE_PURCHASE -> {
                    qmsService.notiWarehouseImportIQCDone(grnEntity.getImportRequestCode());
                    webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_GRN_CREATE_PO, grnEntity.getGrnCode());
                }
                case Constants.IMPORT_TYPE_PRODUCT -> {
                    if (grnEntity.getImportRequestCode().contains("QMS")) {
                        qmsService.notiWarehouseImportfinalQCDone(grnEntity.getImportRequestCode());
                    }
                    webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_GRN_CREATE_PRODUCTION, grnEntity.getGrnCode());
                }
                case Constants.IMPORT_TYPE_SURPLUS_MATERIAL -> webSocketService.sendNotifyToGroupV2(
                    NotificationEnum.WMS_GRN_CREATE_SURPLUS,
                    grnEntity.getGrnCode()
                );
                case Constants.IMPORT_TYPE_CONSIGNMENT -> webSocketService.sendNotifyToGroupV2(
                    NotificationEnum.WMS_GRN_CREATE_CONSIGNMENT,
                    grnEntity.getGrnCode()
                );
                case Constants.IMPORT_TYPE_FAULT -> webSocketService.sendNotifyToGroupV2(
                    NotificationEnum.WMS_GRN_CREATE_RETURN,
                    grnEntity.getGrnCode()
                );
                case Constants.IMPORT_TYPE_OTHER -> webSocketService.sendNotifyToGroupV2(
                    NotificationEnum.WMS_GRN_CREATE_OTHER,
                    grnEntity.getGrnCode()
                );
                default -> throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.importType");
            }
        }
        if (fileInput != null) {
            try {
                grnEntity.setStatus(Constants.GRN_STATUS_SIGNED);
                fileDataService.uploadMultipleFileGrnCode(grnEntity.getGrnCode(), fileInput, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        } else {
            grnEntity.setStatus(Constants.GRN_STATUS_UNSIGNED);
        }
        ImportRequestEntity importRequestEntity = importRequestRepository
            .findByImportRequestCodeAndIsActiveTrue(grnRequest.getGrnDTO().getImportRequestCode())
            .get(0);
        //Kiểm tra đóng yêu cầu tại đây
        //Sau khi đóng yêu cầu, kiểm tra có thể đóng po, contract hay chưa
        if (!itemRepository.checkIfItemHaveOpenQuantityExists(importRequestEntity.getImportRequestCode())) {
            importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_COMPLETE);
            if (importRequestEntity.getImportType() == (Constants.IMPORT_TYPE_PURCHASE)) {
                PurchaseOrderEntity purchaseOrderEntity = purchaseOrderRepository.findByPoCode(importRequestEntity.getPoCode()).get(0);
                purchaseOrderEntity.setStatus(Constants.PURCHASE_ORDER.STATUS_CLOSE);
                purchaseOrderRepository.save(purchaseOrderEntity);
            } else if (importRequestEntity.getImportType() == Constants.IMPORT_TYPE_CONSIGNMENT) {
                ConsignmentContractEntity consignmentContractEntity =
                    consignmentContractRepository.findByConsignmentContractCodeAndIsActive(
                        importRequestEntity.getConsignmentContractCode(),
                        true
                    );
                consignmentContractEntity.setStatus(Constants.CONTRACT_STATUS_OPEN);
                consignmentContractRepository.save(consignmentContractEntity);
            }
        } else { //Nếu chưa đóng được, kiểm tra trạng thái hàng hóa còn lại để cập nhật trạng thái yêu cầu tương ứng
            //TODO: nếu có hàng qc pass => yêu cầu mới
            if (itemRepository.isItemExistsByStatus(importRequestEntity.getImportRequestCode(), Constants.ITEM.STATUS_QC_PASS)) {
                importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
            } else { //Nếu không có pass và có fail => chờ xử lý
                if (itemRepository.isItemExistsByStatus(importRequestEntity.getImportRequestCode(), Constants.ITEM.STATUS_QC_FAIL)) {
                    importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_WAIT_TO_HANDLE);
                } //Nếu không => đã gửi iqc
                else {
                    importRequestEntity.setStatus(Constants.IQC.STATUS_SENT);
                }
            }
        }

        // Chạy luồng cập nhật mã kho cho yêu cầu nhập kho SAP nếu phiếu nhập kho này đồng bộ từ SAP về
        if (grnRequest.getGrnDTO() != null) {
            GrnDTO grnDTO = grnRequest.getGrnDTO();
            if (
                grnDTO.getWarehouseCode() != null &&
                    grnDTO.getImportRequestCode() != null &&
                    grnDTO.getImportRequestCode().trim().toUpperCase().contains("SAP")
            ) {
                logger.info("Running into update warehouse code of SAP import request!");

                Optional<ImportRequestEntity> importRequestOptional = importRequestRepository.findByImportRequestCode(
                    grnDTO.getImportRequestCode().trim()
                );

                if (importRequestOptional.isPresent()) {
                    ImportRequestEntity importRequest = importRequestOptional.get();
                    importRequest.setWarehouseCode(grnDTO.getWarehouseCode());
                    importRequestRepository.save(importRequest);
                    logger.info("Update warehouse code of SAP import request successfully!");
                }
            }
        }

        importRequestRepository.save(importRequestEntity);
        grnRepository.save(grnEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success(Message.GRN.CREATE_SUCCESS));
    }

    @Transactional
    public ResponseEntity<CommonResponse> createGrn(GrnRequest grnRequest, List<MultipartFile> fileInput) throws IOException {
        /// Check thông tin đầu vào
        if (!grnRequest.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().message("Missing input data"));
        }

        if (
            importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 5).isEmpty() &&
                importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 6).isEmpty() &&
                importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 9).isEmpty()
        ) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Yêu cầu nhập kho không hợp lệ"));
        }

        if (importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 10) == null) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Yêu cầu nhập kho đã hoàn thành"));
        }
        for (ItemDTO itemDTO : grnRequest.getListItem()) {
            for (PackageDTO packageDTO : itemDTO.getListPackage() ) {
                if (packageDTO.getLocationCode() == null || packageDTO.getLocationCode().isEmpty()) {
                    return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(new CommonResponse<>().errorCode("400").isOk(false).message("Không được để trống vị trí"));
                }
            }
        }

        /// Tạo thông tin phiếu
        GrnEntity grnEntity;
        grnEntity = grnEntityMapper.toEntity(grnRequest.getGrnDTO());
        grnEntity.setGrnCode(
            "PN-FCIM-" + String.format("%07d", (grnRepository.count() > 0 ? grnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
        );
        grnEntity.setDocDate(Instant.now());
        grnEntity.setImportStatus(Constants.GRN_UNIMPORTED);
        grnRepository.save(grnEntity);

        /// Lấy thông tin item
        for (ItemDTO item : grnRequest.getListItem()) {
            ItemEntity itemEntity = new ItemEntity();
            itemEntity.setImportRequestCode(item.getImportRequestCode());
            itemEntity.setGrnCode(grnEntity.getGrnCode());
            itemEntity.setProductCode(item.getProductCode());
            itemEntity.setItemName(item.getItemName());
            itemEntity.setRequestQuantity(item.getRequestQuantity());
            itemEntity.setUom(item.getUom());
            itemEntity.setIsActive(true);
            itemEntity.setActualQuantity(item.getActualQuantity());
            itemEntity.setInventoryQuantity(item.getActualQuantity() + item.getInventoryQuantity());
            itemEntity.setOpenQuantity(item.getRequestQuantity() - item.getActualQuantity());
            itemEntity.setWarehouseCode(item.getWarehouseCode());
            itemEntity.setImportDate(Instant.now());

            ItemEntity itemRequest = itemRepository.findAllByImportRequestCodeAndProductCodeAndGrnCodeNullAndIsActiveTrue(
                item.getImportRequestCode(),
                item.getProductCode()
            );
            itemEntity.setVendorCode(itemRequest.getVendorCode());
            itemRepository.save(itemEntity);

            /// Lưu vị trí
            for (PackageDTO packageDTO : item.getListPackage()) {
                PackageEntity packageEntity = new PackageEntity();
                packageEntity.setItemId(itemEntity.getId());
                packageEntity.setGrnCode(grnEntity.getGrnCode());
                packageEntity.setStatus(Constants.PACKAGE_STATUS_LOCATION_ASSIGNED);
                packageEntity.setItemQuantity(packageDTO.getItemQuantity());
                packageEntity.setPackageQuantity(packageDTO.getPackageQuantity());
                packageEntity.setImportPackageQuantity(packageDTO.getPackageQuantity());
                packageEntity.setWarehouseCode(packageDTO.getWarehouseCode());
                packageEntity.setLocationCode(packageDTO.getLocationCode());
                packageEntity.setLocationName(packageDTO.getLocationName());
                packageRepository.save(packageEntity);


                /// Tác động tồn đến bảng wms_stock_location
                Optional<StockLocationEntity> stockLocationEntity = stockLocationRepository.findByLocationCodeAndItemCodeAndIsActiveTrue(packageDTO.getLocationCode(), item.getProductCode());
                if (stockLocationEntity.isPresent()) {
                    StockLocationEntity stockLocation = stockLocationEntity.get();
                    stockLocation.setStockLocationQuantity(
                        stockLocation.getStockLocationQuantity()
                            + (packageDTO.getItemQuantity() * packageDTO.getPackageQuantity())
                    );

                    stockLocationRepository.save(stockLocation);
                } else {
                    StockLocationEntity newStockLocation = new StockLocationEntity();
                    newStockLocation.setIsActive(true);
                    newStockLocation.setStockLocationQuantity(packageDTO.getItemQuantity().doubleValue() * packageDTO.getPackageQuantity().doubleValue());
                    newStockLocation.setItemCode(item.getProductCode());
                    newStockLocation.setItemName(item.getItemName());
                    newStockLocation.setLocationCode(packageDTO.getLocationCode());
                    newStockLocation.setLocationName(packageDTO.getLocationName());
                    newStockLocation.setUom(item.getUom());
                    newStockLocation.setWarehouseCode(item.getWarehouseCode());

                    stockLocationRepository.save(newStockLocation);
                }

                /// Tác động tồn đến bảng wms_stock_location_report
                ItemGroupEntity itemGroupEntity = itemGroupRepository.findByItemCode(item.getProductCode());
                StockReportEntity stockReportEntity = new StockReportEntity();
                stockReportEntity.setDocDate(Instant.now());
                stockReportEntity.setInQuantity(packageDTO.getItemQuantity().doubleValue() * packageDTO.getPackageQuantity().doubleValue());
                stockReportEntity.setItemCode(item.getProductCode());
                stockReportEntity.setItemName(item.getItemName());
                stockReportEntity.setOutQuantity(0.0);
                stockReportEntity.setWarehouseCode(item.getWarehouseCode());
                stockReportEntity.setItemGroupId(itemGroupEntity.getItemGroupId());
                stockReportEntity.setItemGroupName(itemGroupEntity.getItemGroupName());

                stockReportEntityRepository.save(stockReportEntity);

            }

            /// Lưu lại toàn bộ số lg đã nhập Inventory = tổng actual từ các bản ghi cùng importEquestCode và ProductCode
            Double receiptedQuantity = itemRepository.slgTon(itemEntity.getImportRequestCode(), itemEntity.getProductCode());

            itemRequest.setInventoryQuantity(receiptedQuantity);
            if (itemRequest.getRequestQuantity() - receiptedQuantity < 0.0) {
                itemRequest.setOpenQuantity(0.0);
            }
            else {
                itemRequest.setOpenQuantity(itemRequest.getRequestQuantity() - receiptedQuantity);
            }
            itemRepository.save(itemRequest);

        }

        /// Kiểm tra đóng yêu cầu nhập kho
        List<ItemEntity> itemEntityList = itemRepository.findItemOrigin(grnRequest.getGrnDTO().getImportRequestCode());
        Optional<ImportRequestEntity> importRequestOrigin = importRequestRepository.findByImportRequestCode(grnRequest.getGrnDTO().getImportRequestCode());

        if (importRequestOrigin.isPresent()) {
            ImportRequestEntity importRequest = importRequestOrigin.get();

            boolean allClosed = itemEntityList.stream()
                .allMatch(item -> item.getOpenQuantity() == 0.0);

            importRequest.setStatus(allClosed ? 10 : 9);

            importRequestRepository.save(importRequest);
        }

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success(Message.GRN.CREATE_SUCCESS));
    }

    public void closeWo (String woCode, String productCode) {
        List<ImportRequestEntity> importRequestEntities = importRequestRepository.findByWoCode(woCode);
        int checkStatusWo = 0;
        for (ImportRequestEntity importRequestEntity : importRequestEntities) {
            if (importRequestEntity.getStatus() == 10) {
                checkStatusWo++;
                if (checkStatusWo == importRequestEntities.size()) {
                    apsService.finishWorkOrder(woCode, productCode);
                }
            }
        }
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(ImportRequestEntity importRequestEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : importRequestEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(importRequestEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(
                        new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(importRequestEntity).toString())
                    );
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    private List<WmsBusinessDetailLogEntity> toDetailLogV2(GrnEntity grnEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : grnEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(grnEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(grnEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    /**
     * - Nếu phiếu nháp có lý do từ chối => chỉ cập nhật số lượng thực nhập
     * item list: sửa số lượng thực nhập
     * - kiện hàng hóa: thêm status để api tồn không tính các kiện nháp
     * - Sửa lại query của api tồn
     * - Cập nhập hàm xóa kiện nháp
     *
     * @param grnRequest
     * @return Response
     */
    //TODO DONE
    public ResponseEntity<?> createOrUpdateDraft(GrnRequest grnRequest) {
        ItemEntity itemEntity;
        GrnEntity grnEntity;
        List<ItemEntity> list = new ArrayList<>(grnRequest.getListItem().size());
        String message;
        if (StringUtils.isEmpty(grnRequest.getGrnDTO().getGrnCode())) {
            grnEntity = grnEntityMapper.toEntity(grnRequest.getGrnDTO());
            grnEntity.setGrnCode(
                "PN-FCIM-" + String.format("%07d", (grnRepository.count() > 0 ? grnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
            );
            message = "Create Grn draft success";
        } else {
            grnEntity = grnRepository.findByGrnCode(grnRequest.getGrnDTO().getGrnCode());
            grnEntityMapper.updateFromDTO(grnEntity, grnRequest.getGrnDTO());
            message = "Update Grn draft success";
        }
        itemService.updateListItemByGrnCodeV2(grnEntity, grnRequest.getListItem());
        grnEntity.setStatus(0);
        grnRepository.save(grnEntity);
        businessLogService.insertInsertionLog(Constants.FUNCTION.LIST_RECEIPT, toDetailLogV2(grnEntity));

        // Chạy luồng cập nhật mã kho cho yêu cầu nhập kho SAP nếu phiếu nhập kho này đồng bộ từ SAP về
        if (grnRequest.getGrnDTO() != null) {
            GrnDTO grnDTO = grnRequest.getGrnDTO();
            if (
                grnDTO.getWarehouseCode() != null &&
                    grnDTO.getImportRequestCode() != null &&
                    grnDTO.getImportRequestCode().trim().toUpperCase().contains("SAP")
            ) {
                logger.info("Running into update warehouse code of SAP import request!");

                Optional<ImportRequestEntity> importRequestOptional = importRequestRepository.findByImportRequestCode(
                    grnDTO.getImportRequestCode().trim()
                );

                if (importRequestOptional.isPresent()) {
                    ImportRequestEntity importRequest = importRequestOptional.get();
                    importRequest.setWarehouseCode(grnDTO.getWarehouseCode());
                    importRequestRepository.save(importRequest);
                    logger.info("Update warehouse code of SAP import request successfully!");
                }
            }
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success(message));
    }

    /**
     * - Nếu phiếu nháp có lý do từ chối => chỉ cập nhật số lượng thực nhập
     * item list: sửa số lượng thực nhập
     * - kiện hàng hóa: thêm status để api tồn không tính các kiện nháp
     * - Sửa lại query của api tồn
     * - Cập nhập hàm xóa kiện nháp
     *
     * @param grnRequest
     * @return Response
     */
    @Transactional
    public ResponseEntity<CommonResponse> createOrUpdateGrnDraftV2(GrnRequest grnRequest, List<MultipartFile> fileInput)
        throws IOException {
        //check if null exists among required fields
        if (!grnRequest.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().message("Missing input data"));
        }
        //Nếu điền importRequestCode, kiểm tra trạng thái có = "Chờ xử lý" hoặc "Chờ nhập kho"
        if (
            importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 5).isEmpty() &&
                importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 6).isEmpty() &&
                importRequestRepository.findAllByImportRequestCodeAndStatus(grnRequest.getGrnDTO().getImportRequestCode(), 9).isEmpty()
        ) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Trạng thái yêu cầu cần ở trạng thái 'Chờ xử lý' or 'Chờ nhập kho'"));
        }
        Double totalItemInPackage;
        Integer totalLocationPackage;
        for (ItemDTO item : grnRequest.getListItem()) {
            if (item.getActualQuantity() == null) {
                return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new CommonResponse<>().result("400", "ActualQuantity can not be empty", false));
            } else {
                if (item.getActualQuantity() <= 0) {
                    return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(new CommonResponse<>().result("400", "ActualQuantity must bigger than 0", false));
                }
            }
            totalItemInPackage = 0D;
            for (PackageDTO packageDTO : item.getListPackage()) {
                totalLocationPackage = 0;
                totalItemInPackage += (packageDTO.getItemQuantity() * packageDTO.getPackageQuantity());
                //                for (LocationPackageDTO locationPackageDTO : packageDTO.getListLocationPackage()) {
                //                    totalLocationPackage += locationPackageDTO.getPackageQuantity();
                //                }
                if (!totalLocationPackage.equals(packageDTO.getPackageQuantity())) {
                    System.err.println("totalLocationPackage: " + totalLocationPackage);
                    return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(new CommonResponse<>().result("400", "Tổng kiện hàng gán vị trí chưa đúng số lượng kiện", false));
                }
            }
            if (!totalItemInPackage.equals(item.getActualQuantity())) {
                System.err.println("item.getActualQuantity(): " + item.getActualQuantity());
                System.err.println("totalItemInPackage: " + totalItemInPackage);
                return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new CommonResponse<>().result("400", "Tổng số hàng trong kiện chưa đúng số lượng thực nhập", false));
            }
        }
        GrnEntity grnEntity;
        String message;
        //Nếu phiếu chưa tồn tại
        if (StringUtils.isEmpty(grnRequest.getGrnDTO().getGrnCode())) {
            grnEntity = grnEntityMapper.toEntity(grnRequest.getGrnDTO());
            grnEntity.setGrnCode(
                "PN-FCIM-" + String.format("%07d", (grnRepository.count() > 0 ? grnRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
            );
            message = "Create Grn success";
            mailService.sendMailWhenHaveNewGrn(
                emailConfigurationRepository.findById(4).orElse(null),
                grnEntity.getGrnCode(),
                "http://mksmart.xfactory.vn/wms/manage-warehouse-receipt/good-receipt-note/" + grnEntity.getGrnCode()
            );
        } else { //nếu phiếu đã tồn tại
            grnEntity = grnRepository.findByGrnCode(grnRequest.getGrnDTO().getGrnCode());
            grnEntityMapper.updateFromDTO(grnEntity, grnRequest.getGrnDTO());
            message = "Update Grn draft success";
        }
        itemService.updateListItemByGrnCodeV2(grnEntity, grnRequest.getListItem());
        if (fileInput != null) {
            try {
                grnEntity.setStatus(Constants.GRN_STATUS_SIGNED);
                fileDataService.uploadMultipleFileGrnCode(grnEntity.getGrnCode(), fileInput, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        } else {
            grnEntity.setStatus(Constants.GRN_STATUS_UNSIGNED);
        }
        grnEntity.setImportStatus(Constants.GRN_UNIMPORTED);
        ImportRequestEntity importRequestEntity = importRequestRepository
            .findByImportRequestCodeAndIsActiveTrue(grnRequest.getGrnDTO().getImportRequestCode())
            .get(0);
        //Kiểm tra đóng yêu cầu tại đây
        //Sau khi đóng yêu cầu, kiểm tra có thể đóng po, contract hay chưa
        if (!itemRepository.checkIfItemHaveOpenQuantityExists(importRequestEntity.getImportRequestCode())) {
            importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_COMPLETE);
            if (importRequestEntity.getImportType() == (Constants.IMPORT_TYPE_PURCHASE)) {
                PurchaseOrderEntity purchaseOrderEntity = purchaseOrderRepository.findByPoCode(importRequestEntity.getPoCode()).get(0);
                purchaseOrderEntity.setStatus(Constants.PURCHASE_ORDER.STATUS_CLOSE);
                purchaseOrderRepository.save(purchaseOrderEntity);
            } else if (importRequestEntity.getImportType() == Constants.IMPORT_TYPE_CONSIGNMENT) {
                ConsignmentContractEntity consignmentContractEntity =
                    consignmentContractRepository.findByConsignmentContractCodeAndIsActive(
                        importRequestEntity.getConsignmentContractCode(),
                        true
                    );
                consignmentContractEntity.setStatus(Constants.CONTRACT_STATUS_OPEN);
                consignmentContractRepository.save(consignmentContractEntity);
            }
        } else {
            importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_IMPORTING);
        }
        importRequestRepository.save(importRequestEntity);
        grnRepository.save(grnEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse().success(message));
    }

    //TODO DONE
    public ResponseEntity<CommonResponse> deleteGrn(String grnCode) {
        GrnEntity grnEntity = grnRepository.findByGrnCode(grnCode);
        if (grnEntity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse().message("Grn not exist"));
        }
        grnEntity.setIsActive(false);
        grnRepository.save(grnEntity);
        businessLogService.insertDeleteLog(Constants.FUNCTION.LIST_DELIVERY_BILL, toDeletionLogDetail(grnEntity));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("delete Grn success"));
    }

    public <T> List<WmsBusinessDetailLogEntity> toDeletionLogDetail(T entity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(entity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).lastValue(field.get(entity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public ResponseEntity<CommonResponse> updateGrn(String grnCode, GrnRequest grnRequest) {
        if (!grnRequest.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().message("Missing input data"));
        }
        GrnEntity grnEntity = grnRepository.findByGrnCode(grnCode);
        if (grnEntity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse().message("Grn not exist"));
        }
        ItemEntity itemEntity;
        List<ItemEntity> list = new ArrayList<>(grnRequest.getListItem().size());
        if (grnEntity.getStatus() == 0) {
            //grnEntityMapper.updateFromDTO(grnEntity, grnRequest.getGrnDTO());
            grnEntity.setWarehouseCode(grnRequest.getGrnDTO().getWarehouseCode());
            grnEntity.setShipper(grnRequest.getGrnDTO().getShipper());
            grnEntity.setNote(grnRequest.getGrnDTO().getNote());
            grnEntity.setStatus(grnRequest.getGrnDTO().getStatus());
            grnRepository.save(grnEntity);
        } else if (grnEntity.getStatus() == 2) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "This Grn is already approved", false));
        } else {
            grnEntity.setStatus(grnRequest.getGrnDTO().getStatus());
            grnRepository.save(grnEntity);
        }
        for (ItemDTO itemDTO : grnRequest.getListItem()) {
            itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());
            itemEntity.setActualQuantity(itemDTO.getActualQuantity());
            list.add(itemEntity);
        }
        itemRepository.saveAll(list);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("update Grn success"));
    }

    /**
     * Xác nhận lưu hàng
     * Dùng khi cần cập nhật lưu hàng không qua mobile
     * Cập nhật tất cả số lượng hàng của kiện thành đã lưu
     *
     * @param grnCode
     * @return
     */
    public ResponseEntity<?> updateImportStatus(String grnCode) {
        String username = SecurityUtils.getCurrentUserLogin().get();
        GrnEntity grnEntity = grnRepository.findByGrnCode(grnCode);
        GrnEntity grnEntityOld = grnEntity;
        if (grnEntity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse().message(Message.GRN.NOT_EXIST));
        }
        // query tất cả locationPackage theo grnCode
        List<LocationPackageEntity> locationPackageEntities = locationPackageRepository.findAllByGrnCode(grnCode);
        // Lướt qua từng phần tử, set putawayQuantity = import_package_quantity
        for (LocationPackageEntity locationPackage : locationPackageEntities) {
            locationPackage.setPutawayQuantity(locationPackage.getImportPackageQuantity());
        }
        grnEntity.setImportStatus(Constants.GRN_IMPORTED);
        grnEntity.setApproverName(username);
        locationPackageRepository.saveAll(locationPackageEntities);
        grnRepository.save(grnEntity);
        businessLogService.insertUpdateLog(
            Constants.FUNCTION.LIST_REQUIRE_STORAGE,
            businessLogService.toUpdateLogDetail(grnEntityOld, grnEntity)
        );
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Lưu kho thành công"));
    }
}
