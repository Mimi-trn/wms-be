package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.PurchaseOrderCustomRepository;
import com.facenet.wms.service.dto.PurchaseOrderDTO;
import com.facenet.wms.service.dto.PurchaseOrderItemDTO;
import com.facenet.wms.service.dto.VendorParamDTO;
import com.facenet.wms.service.dto.custom.SearchPODTO;
import com.facenet.wms.service.dto.excel.PurchaseOrderExcel;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PurchaseOrderRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.mapper.PurchaseOrderItemMapper;
import com.facenet.wms.service.mapper.PurchaseOrderMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.ExcelUtils;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.*;

import com.facenet.wms.service.utils.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PurchaseOrderService {

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private PurchaseOrderItemRepository itemRepository;

    @Autowired
    private ParamRepository paramRepository;

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private PurchaseOrderCustomRepository purchaseOrderCustomRepository;

    @Autowired
    private PurchaseOrderItemMapper itemMapper;

    @Autowired
    private PurchaseOrderItemService itemService;

    @Autowired
    private VendorParamService vendorParamService;

    @Autowired
    private DateTimeService dateTimeService;

    @Autowired
    private ParamService paramService;

    @Autowired
    private BusinessLogService businessLogService;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private VendorRepository vendorRepository;

    public PurchaseOrderService(PurchaseOrderCustomRepository purchaseOrderCustomRepository) {
        this.purchaseOrderCustomRepository = purchaseOrderCustomRepository;
    }

    public ResponseEntity<?> getListPurchaseOrder(PageFilterInput<SearchPODTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize()); //String sortProperty = input.getSortProperty()!=null ? input.getSortProperty(): "";
        if (input.getSortProperty() != null && !input.getSortProperty().equals("") && input.getPageSize() != 0) {
            pageable =
                PageRequest.of(
                    input.getPageIndex(),
                    input.getPageSize(),
                    Sort.Direction.valueOf(input.getSortOrder()),
                    input.getSortProperty()
                );
        }

        Page<PurchaseOrderEntity> listPurchaseOrder = purchaseOrderCustomRepository.getAll(input, pageable);

        List<PurchaseOrderDTO> pageResult = purchaseOrderMapper.toDto(listPurchaseOrder.getContent());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<PurchaseOrderDTO>>(listPurchaseOrder.getTotalElements()).success().data(pageResult));
    }

    /**
     * Thêm mới yêu cầu mua hàng
     * @param input - Thông tin của po và danh sách hàng hóa
     * @return thông báo thêm mới po thành công
     * @throws JsonProcessingException
     */
    @Transactional
    public ResponseEntity<?> createPurchaseOrder(PurchaseOrderRequest input) throws JsonProcessingException {
        if (input.getPurchaseOrderDTO().getVendorCode() == null || input.getPurchaseOrderDTO().getVendorCode().isEmpty()) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Vui lòng chọn nhà cung cấp", false));
        }
        //auto generate poCode
        if (StringUtils.isEmpty(input.getPurchaseOrderDTO().getPoCode())) {
            String uuid = UUID.randomUUID().toString().replace("-", "");
            String poCode = "PO-" + uuid.substring(0, 6).toUpperCase();
            input.getPurchaseOrderDTO().setPoCode(poCode);
        }
        if (purchaseOrderRepository.findAllByPoCode(input.getPurchaseOrderDTO().getPoCode()).size() > 0) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Purchase order code already exist", false));
        }
        //Nếu là lưu nháp
        if (input.getPurchaseOrderDTO().getStatus() == 0) {
            if (input.getListItem().size() == 0) {} else {
                for (PurchaseOrderItemDTO itemDTO : input.getListItem()) {
                    if (itemDTO.isValid()) {
                        itemDTO.setPoQuantity(itemDTO.getSupplierQuantity() / itemDTO.getExchangeRate());
                        itemDTO.setOpenQuantity(itemDTO.getPoQuantity());
                    }
                    itemDTO.setPoCode(input.getPurchaseOrderDTO().getPoCode());
                }
            }
        } else { //Nếu là gửi duyệt
            if (!input.isValid()) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Input is invalid", false));
            }
            //Cập nhật tỉ số quy đổi giữa đơn vị tính nhà cung cấp và đơn vị tính mặc định của kho
            paramService.updateParam(input.getPurchaseOrderDTO().getCurrency(), input.getPurchaseOrderDTO().getExchangeRate());
            for (PurchaseOrderItemDTO itemDTO : input.getListItem()) {
                itemDTO.setPoCode(input.getPurchaseOrderDTO().getPoCode());
                itemDTO.setPoQuantity(itemDTO.getSupplierQuantity() / itemDTO.getExchangeRate());
                itemDTO.setOpenQuantity(itemDTO.getPoQuantity());
                VendorParamDTO vendorParamDTO = new VendorParamDTO(
                    itemDTO.getProductCode(),
                    itemDTO.getSupplier(),
                    itemDTO.getSupplierUom(),
                    itemDTO.getExchangeRate()
                );
                //Thêm mới hoặc cập nhật đơn vị tính nhà cung cấp
                vendorParamService.createOrUpdateVendorParam(vendorParamDTO);
            }
            input.getPurchaseOrderDTO().setIqcCreated(false);
        }

        VendorEntity vendor = vendorRepository.findByVendorCode(input.getPurchaseOrderDTO().getVendorCode());
        input.getPurchaseOrderDTO().setVendorName(vendor.getVendorName());

        purchaseOrderRepository.save(purchaseOrderMapper.toEntity(input.getPurchaseOrderDTO()));
        itemRepository.saveAll(itemMapper.toEntity(input.getListItem()));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.PURCHASE_ORDER.CREATE_SUCCESS));
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(PurchaseOrderEntity purchaseOrderEntity){
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : purchaseOrderEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(purchaseOrderEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(purchaseOrderEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    /**
     * Cập nhật yêu cầu mua hàng:
     * Cập nhật thông tin của po
     * Xóa các hàng hóa không còn thuộc po, thêm các hàng hóa mới
     * @param input - Thông tin po và danh sách hàng hóa
     * @return thông báo cập nhật thành công
     */
    public ResponseEntity<?> updatePurchaseOrder(PurchaseOrderRequest input) throws JsonProcessingException {
        PurchaseOrderEntity purchaseOrderEntity = purchaseOrderRepository.findByIdAndStatus(input.getPurchaseOrderDTO().getId());
        if (purchaseOrderEntity == null) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "The draft not exist", false));
        }
        PurchaseOrderItemEntity itemEntity;
        //Nếu không có mã po, tự sinh theo format PO-NămThángNgày-Số lượng po được tạo trong ngày
        if (StringUtils.isEmpty(input.getPurchaseOrderDTO().getPoCode())) {
            String poCode =
                "PO-" +
                dateTimeService.getPoDateFormatter().format(LocalDate.now()) +
                String.format("-%02d", purchaseOrderRepository.countAllByCreatedAt() + 1);
            input.getPurchaseOrderDTO().setPoCode(poCode);
        }
        //Kiểm tra mã po có trùng hay không
        if (
            purchaseOrderRepository
                .ifPoCodeAvailableForDraft(input.getPurchaseOrderDTO().getPoCode(), input.getPurchaseOrderDTO().getId())
                .size() >
            0
        ) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Purchase order code already exist", false));
        }
        //Kiểm tra danh sách hàng hóa rỗng hay không
        if (input.getListItem().size() == 0) {
            if (input.getPurchaseOrderDTO().getStatus() == 1) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "List items must not be empty", false));
            }
        } else {
            //Cập nhật danh sác hàng hóa của Po: xóa các hàng hóa không còn thuộc PO
            itemService.deleteItemsByPoNotInList(purchaseOrderEntity.getPoCode(), input.getListItem());
            for (PurchaseOrderItemDTO itemDTO : input.getListItem()) {
                //Nếu là gửi duyệt, validate các trường của hàng hóa
                if (input.getPurchaseOrderDTO().getStatus().equals(Constants.PURCHASE_ORDER.STATUS_OPEN)) {
                    if (!itemDTO.isValid()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().message("Item data is invalid"));
                    }
                }
                //Nếu hàng hóa chưa tồn tại trong db => thêm mới. Nếu đã tồn tại => cập nhật
                if (
                    itemDTO.getId() == null ||
                        itemRepository.findByIdAndPoCodeAndIsActiveTrue(itemDTO.getId(), purchaseOrderEntity.getPoCode()) == null
                ) {
                    itemEntity = itemMapper.toEntity(itemDTO);
                } else {
                    itemEntity = itemRepository.findByIdAndPoCodeAndIsActiveTrue(itemDTO.getId(), purchaseOrderEntity.getPoCode());
                }
                itemDTO.setPoCode(input.getPurchaseOrderDTO().getPoCode());
                itemDTO.setOpenQuantity(itemDTO.getPoQuantity());
                //Nếu là bản nháp, kiểm tra hàng hóa có đủ thông tin để cập nhật số lượng po
                if (input.getPurchaseOrderDTO().getStatus().equals(Constants.PURCHASE_ORDER.STATUS_DRAFT)) {
                    if (itemDTO.isValid()) {
                        itemDTO.setPoQuantity(itemDTO.getSupplierQuantity() / itemDTO.getExchangeRate());
                    }
                } else {
                    itemDTO.setPoQuantity(itemDTO.getSupplierQuantity() / itemDTO.getExchangeRate());
                    VendorParamDTO vendorParamDTO = new VendorParamDTO(
                        itemDTO.getProductCode(),
                        itemDTO.getSupplier(),
                        itemDTO.getSupplierUom(),
                        itemDTO.getExchangeRate()
                    );
                    vendorParamService.createOrUpdateVendorParam(vendorParamDTO);
                }
                itemMapper.updateFromDTO(itemEntity, itemDTO);
                itemEntity.setPoCode(itemDTO.getPoCode());
                itemRepository.save(itemEntity);
            }
            // nếu không phải bản nháp, bắn thông báo
            if (input.getPurchaseOrderDTO().getStatus().equals(Constants.PURCHASE_ORDER.STATUS_OPEN)) {
                webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_PO_CREATE, input.getPurchaseOrderDTO().getPoCode());
            }
        }

        if (input.getPurchaseOrderDTO().getStatus().equals(Constants.PURCHASE_ORDER.STATUS_DRAFT)) {
        } else {
            if (!input.isValid()) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Purchase order data is invalid", false));
            }
            paramService.updateParam(input.getPurchaseOrderDTO().getCurrency(), input.getPurchaseOrderDTO().getExchangeRate());
            if (purchaseOrderRepository.findByPrCode(input.getPurchaseOrderDTO().getPrCode()).size() > 0) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Purchase request code already exist", false));
            }
        }
        purchaseOrderMapper.updateFromDTO(purchaseOrderEntity, input.getPurchaseOrderDTO());
        purchaseOrderEntity.setIqcCreated(false);
        purchaseOrderRepository.save(purchaseOrderEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.PURCHASE_ORDER.UPDATE_SUCCESS));
    }

    public ResponseEntity<?> getAllPurchaseOrderOpen() {
        List<PurchaseOrderEntity> list = purchaseOrderRepository.findByStatus(1);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get purchase order successfully").data(purchaseOrderMapper.toDto(list)));
    }

    public ResponseEntity<?> getPoOpenForImportRequest(PageFilterInput<SearchPODTO> input) {
        Pageable pageable = input.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(input.getPageIndex(), input.getPageSize());
        //List<PurchaseOrderEntity> list = purchaseOrderRepository.findAvailableByStatus(2);
        Page<PurchaseOrderEntity> list = purchaseOrderCustomRepository.getAvailablePo(input, pageable);
        List<PurchaseOrderDTO> purchaseOrderDTOList = purchaseOrderMapper.toDto(list.getContent());
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<PurchaseOrderDTO>>(list.getTotalElements()).success().data(purchaseOrderDTOList));
    }

    public ResponseEntity<?> getPurchaseOrderDetail(String poCode, Boolean qcPassed) {
        if (poCode == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Input data is invalid"));
        }
        List<PurchaseOrderEntity> listPurchaseOrderEntity = purchaseOrderRepository.findAllByPoCode(poCode);
        if (listPurchaseOrderEntity.size() == 0) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Purchase order not exist"));
        }
        List<PurchaseOrderItemEntity> itemEntityList = new ArrayList<>();
        if (qcPassed) {
            itemEntityList = itemRepository.findAllByPoCodeAndStatusAndIsActiveTrue(poCode, 2);
        } else {
            itemEntityList = itemRepository.findAllByPoCodeAndIsActiveTrue(poCode);
        }
        List<PurchaseOrderDTO> purchaseOrderDTOList = purchaseOrderMapper.toDto(listPurchaseOrderEntity);
        List<PurchaseOrderItemDTO> itemDTOList = itemMapper.toDto(itemEntityList);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse().success().data(new PurchaseOrderRequest(purchaseOrderDTOList.get(0), itemDTOList)));
    }

    public ResponseEntity<?> importExcel(MultipartFile file) throws IOException {
        PurchaseOrderExcel purchaseOrderExcel = readPurchaseOrderFromExcel(file.getInputStream());
        purchaseOrderRepository.saveAll(purchaseOrderExcel.getListPurchaseOrder());
        itemRepository.saveAll(purchaseOrderExcel.getListItem());
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Import purchase order successfully"));
    }

    /**
     * Đọc và map dữ liệu từ các cột trong file excel
     * @param file
     * @return
     * @throws IOException
     */
    private PurchaseOrderExcel readPurchaseOrderFromExcel(InputStream file) throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook(file);
        Sheet purchaseOrderSheet = workbook.getSheetAt(workbook.getSheetIndex(Constants.EXCEL.SHEET_PURCHASE_ORDER));
        Sheet itemSheet = workbook.getSheetAt(workbook.getSheetIndex(Constants.EXCEL.SHEET_PURCHASE_ORDER_ITEM));
        PurchaseOrderExcel purchaseOrderExcel = new PurchaseOrderExcel();
        List<PurchaseOrderEntity> listPurchaseOrder = new ArrayList<>();
        List<PurchaseOrderItemEntity> listItem = new ArrayList<>();

        //Lưu tên cột và index vào map
        Map<String, Integer> colMapByNamePo = new HashMap<String, Integer>();
        if (purchaseOrderSheet.getRow(0).cellIterator().hasNext()) {
            for (int j = 0; j < purchaseOrderSheet.getRow(0).getLastCellNum(); j++) {
                colMapByNamePo.put((purchaseOrderSheet.getRow(0).getCell(j).getStringCellValue().trim().toLowerCase()), j);
            }
        }
        Map<String, Integer> colMapByNameItem = new HashMap<String, Integer>();
        if (itemSheet.getRow(0).cellIterator().hasNext()) {
            for (int j = 0; j < itemSheet.getRow(0).getLastCellNum(); j++) {
                colMapByNameItem.put((itemSheet.getRow(0).getCell(j).getStringCellValue().trim().toLowerCase()), j);
            }
        }

        for (Row row : purchaseOrderSheet) {
            if (row.getRowNum() == 0) continue;
            if (row.getCell(1) == null) break;

            PurchaseOrderEntity entity = new PurchaseOrderEntity();

            entity.setPoCode(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_PO_CODE))));
            entity.setPrCode(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_PR_CODE))));
            entity.setSource(
                Objects.requireNonNull(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_SOURCE)))).equalsIgnoreCase("Trong nước".trim())
                    ? Integer.valueOf(1)
                    : Objects.requireNonNull(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_SOURCE)))).equalsIgnoreCase("Ngoài nước".trim()) ? 0 : null
            );
//            entity.setDocumentAt(LocalDate.parse(Objects.requireNonNull(ExcelUtils.getStringCellValue(row.getCell(3)))));
//            entity.setDeliveryAt(LocalDate.parse(Objects.requireNonNull(ExcelUtils.getStringCellValue(row.getCell(4)))));
            entity.setDocumentAt(Objects.requireNonNull(ExcelUtils.getDateCell(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_DOCUMENT_AT)))));
            entity.setDeliveryAt(Objects.requireNonNull(ExcelUtils.getDateCell( row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_DELIVERY_AT)))));
            entity.setStatus(
                Objects.requireNonNull(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_STATUS)))).equalsIgnoreCase("Đã duyệt - Mở")
                    ? Integer.valueOf(Constants.PURCHASE_ORDER.STATUS_OPEN)
                    : Objects.requireNonNull(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_STATUS)))).equalsIgnoreCase("Đã duyệt - Đóng") ? Constants.PURCHASE_ORDER.STATUS_CLOSE : null
            );
            entity.setCurrency(paramRepository.findByParamValueIgnoreCase(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_CURRENCY))).toLowerCase()).get(0).getParamId());
            entity.setExchangeRate(ExcelUtils.getNumberCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_EXCHANGE_RATE_PRICE))));
            entity.setNote(ExcelUtils.getStringCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_NOTE))));
            entity.setDiscount(ExcelUtils.getNumberCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_DISCOUNT))));
            entity.setTax(ExcelUtils.getNumberCellValue(row.getCell(colMapByNamePo.get(Constants.EXCEL.CELL_TAX))));

            listPurchaseOrder.add(entity);
        }

        for (Row row : itemSheet) {
            if (row.getRowNum() == 0) continue;
            if (row.getCell(1) == null) break;

            PurchaseOrderItemEntity entity = new PurchaseOrderItemEntity();

            entity.setPoCode(ExcelUtils.getStringCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_PO_CODE))));
            entity.setProductCode(ExcelUtils.getStringCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_PRODUCT_CODE))));
            entity.setItemName(ExcelUtils.getStringCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_ITEM_NAME))));
            entity.setDescription(ExcelUtils.getStringCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_DESCRIPTION))));
            entity.setSupplier(ExcelUtils.getStringCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_SUPPLIER))));
            entity.setSupplierUom(paramRepository.findByParamValueIgnoreCase(ExcelUtils.getStringCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_SUPPLIER_UOM)))).get(0).getParamValue());
            entity.setUom(ExcelUtils.getStringCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_UOM))));
            entity.setExchangeRate(ExcelUtils.getNumberCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_EXCHANGE_RATE))));
            entity.setSupplierQuantity(ExcelUtils.getNumberCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_SUPPLIER_QUANTITY))));
            entity.setSupplierUnitPrice(ExcelUtils.getNumberCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_SUPPLIER_UNIT_PRICE))));
            entity.setDiscount(ExcelUtils.getNumberCellValue(row.getCell(colMapByNameItem.get(Constants.EXCEL.CELL_DISCOUNT))));
            listItem.add(entity);
        }

        purchaseOrderExcel.setListPurchaseOrder(listPurchaseOrder);
        purchaseOrderExcel.setListItem(listItem);

        file.close();
        return purchaseOrderExcel;
    }

//    private Boolean canClosePurchaseOrder(String poCode) {
//        List<ItemEntity> itemList = itemRepository.findAllByGrnCodeAndIsActiveTrue(poCode);
//        for (ItemEntity item : itemList) {
//            if (item.getActualQuantity() > 0) {
//                return false;
//            }
//        }
//        return true;
//    }
}
