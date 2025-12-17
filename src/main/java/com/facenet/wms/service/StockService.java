package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.ItemCustomRepository;
import com.facenet.wms.repository.custom.ItemExportCustomRepository;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.StockLocationDTO;
import com.facenet.wms.service.dto.StockReportEntityDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.StockLocationRequest;
import com.facenet.wms.service.dto.request.StockReportFilter;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Utils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.StringExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.io.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StockService {

    private final Logger log = LoggerFactory.getLogger(StockService.class);

    @Autowired
    private StockCustomRepositorty stockCustomRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockReportEntityRepository stockReportEntityRepository;

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private GdnRepository gdnRepository;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private ItemExportRepository itemExportRepository;

    @Autowired
    private ItemCustomRepository itemCustomRepository;

    @Autowired
    private ItemExportCustomRepository itemExportCustomRepository;

    @Autowired
    private ImportTypeRepository importTypeRepository;

    @Autowired
    private StockLocationRepository stockLocationRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ItemRepository itemRepository;

    public PageResponse<List<StockDTO>> getStockByLogicalWarehouse(PageFilterInput<StockDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<StockDTO> list = stockCustomRepository.getStockByLogicalWarehouse(filterInput, pageable);
        return new PageResponse<List<StockDTO>>(list.getTotalElements()).success().data(list.getContent());
    }

    /**
     * Cập nhật Số lượng tồn, số lượng hold (Nếu là nhập kho ký gửi), số lượng khả dụng sau khi nhập hàng hóa
     * Hàng hóa tồn trong kho. Nếu chưa có, thêm mới bản ghi
     * Nếu là nhập kho ký gửi, tăng số lượng hold, giảm số lượng khả dụng
     * Số lượng tồn = Số lượng tồn + số lượng thực nhập
     * Số lượng hold = Số lượng hold + số lượng thực nhập (nếu import type = 4)
     * Số lượng khả dụng = Số lượng tồn - số lượng hold
     *
     * @param item
     * @param importType
     */
    public void CreateOrUpdateStockQuantity(ItemEntity item, Integer importType, Double actualQuantity) {
        ImportRequestEntity importRequestEntity = importRequestRepository
            .findByImportRequestCodeAndIsActiveTrue(item.getImportRequestCode())
            .get(0);
        if (
            stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
                item.getProductCode(),
                importRequestEntity.getWarehouseCode()
            ) ==
            null
        ) {
            StockEntity.StockEntityBuilder stockBuilder = StockEntity.builder();
            if (importType.equals(Constants.IMPORT_TYPE_CONSIGNMENT)) {
                stockBuilder.holdQuantity(actualQuantity);
                //                    .availableQuantity(0D);
            } else {
                stockBuilder.holdQuantity(0D);
                //                    .availableQuantity(actualQuantity);
            }
            stockBuilder
                .productCode(item.getProductCode())
                .itemName(item.getItemName())
                .warehouseCode(importRequestEntity.getWarehouseCode())
                .itemGroup(item.getItemGroupId())
                .description(item.getDescription())
                .uom(item.getUom())
                .remainQuantity(actualQuantity)
                .isActive(true);
            stockRepository.save(stockBuilder.build());
            log.info("Create new stock successfully");
        } else {
            StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
                item.getProductCode(),
                importRequestEntity.getWarehouseCode()
            );
            stockEntity.setRemainQuantity((stockEntity.getRemainQuantity() > 0 ? stockEntity.getRemainQuantity() : 0) + actualQuantity);
            if (importType.equals(Constants.IMPORT_TYPE_CONSIGNMENT)) {
                stockEntity.setHoldQuantity(actualQuantity);
                //                stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
                //                    (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
            }
            stockRepository.save(stockEntity);
        }
    }

    /**
     * Sau khi duyệt phiếu xuất => chuyển hàng hóa về kho sản xuất
     * Trừ hàng hóa tồn, hàng khả dụng trong kho được điền trong phiếu
     * Cộng hàng hóa tồn, hàng hóa khả dụng trong kho sản xuất
     * @param itemExportEntity
     */
    //    public void updateStockAfterApproveGdnMaterial(ItemExportEntity itemExportEntity) {
    //        ExportRequestEntity exportRequestEntity = exportRequestRepository
    //            .findByExportRequestCodeAndIsActiveTrue(itemExportEntity.getExportRequestCode());
    //        WoMaterialExportEntity woMaterialExportEntity =
    //            woMaterialExportRepository.findByIdAndIsActiveTrue(itemExportEntity.getMaterialId());
    //        //Tìm hàng tồn trong kho ghi trong phiếu
    //        StockEntity stockEntity = stockRepository
    //            .findByProductCodeAndWarehouseCodeAndIsActiveTrue(
    //                woMaterialExportEntity.getProductCode(), exportRequestEntity.getWarehouseCode());
    //        if (stockEntity == null) {
    //            throw new CustomException(HttpStatus.NOT_FOUND, "stock.notfound");
    //        }
    //        //trừ hold
    ////        stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() - itemExportEntity.getActualQuantity());
    //        //Trừ hàng hóa tồn trong kho được điền trong phiếu
    //        stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - itemExportEntity.getActualQuantity());
    ////        stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
    ////            (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
    //        //Tìm hàng hóa tồn trong kho sản xuất
    //        StockEntity stockEntity2 = stockRepository
    //            .findByProductCodeAndWarehouseCodeAndIsActiveTrue(
    //                woMaterialExportEntity.getProductCode(), Constants.PRODUCTION_WAREHOUSE
    //            );
    //        //Kiểm tra tồn tại hàng hóa tồn trong kho sản xuất
    //        //Nếu tồn tại thì cộng tồn, Nếu không thì tạo mới
    //        if (stockEntity2 == null) {
    //            StockEntity.StockEntityBuilder stockBuilder = StockEntity.builder();
    //            stockBuilder
    //                .productCode(woMaterialExportEntity.getProductCode())
    //                .itemName(woMaterialExportEntity.getItemName())
    //                .warehouseCode(Constants.PRODUCTION_WAREHOUSE)
    //                .itemGroup(woMaterialExportEntity.getItemGroup())
    //                .description(woMaterialExportEntity.getDescription())
    //                .uom(woMaterialExportEntity.getUom())
    //                .remainQuantity(itemExportEntity.getActualQuantity())
    //                .availableQuantity(itemExportEntity.getActualQuantity())
    //                .holdQuantity(0D)
    //                .isActive(true);
    //            stockRepository.save(stockBuilder.build());
    //        } else {
    //            stockEntity2.setRemainQuantity(stockEntity2.getRemainQuantity() + itemExportEntity.getActualQuantity());
    ////            stockEntity2.setHoldQuantity(stockEntity2.getHoldQuantity() + itemExportEntity.getActualQuantity());
    ////            stockEntity2.setAvailableQuantity(stockEntity2.getRemainQuantity() -
    ////                (stockEntity2.getHoldQuantity() > 0 ? stockEntity2.getHoldQuantity() : 0));
    //            stockRepository.save(stockEntity2);
    //        }
    //        stockRepository.save(stockEntity);
    //    }

    //    public void updateStockAfterApproveGdnProduct(ItemExportEntity itemExportEntity) {
    //        ExportRequestEntity exportRequestEntity = exportRequestRepository
    //            .findByExportRequestCodeAndIsActiveTrue(itemExportEntity.getExportRequestCode());
    //        WoProductExportEntity woProductExportEntity =
    //            woProductExportRepository.findByIdAndIsActiveTrue(itemExportEntity.getProductId());
    //        //Tìm hàng tồn trong kho ghi trong phiếu
    //        StockEntity stockEntity = stockRepository
    //            .findByProductCodeAndWarehouseCodeAndIsActiveTrue(
    //                woProductExportEntity.getProductCode(), exportRequestEntity.getWarehouseCode());
    //        if (stockEntity == null) {
    //            throw new CustomException(HttpStatus.NOT_FOUND, "stock.notfound");
    //        }
    //        //trừ hold
    ////        stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() - itemExportEntity.getActualQuantity());
    //        //Trừ hàng hóa từ kho tồn trong phiếu
    //        stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - itemExportEntity.getActualQuantity());
    ////        stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
    ////            (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
    //        stockRepository.save(stockEntity);
    //    }

    //    public void updateStockAfterApproveGdnOther(ItemExportEntity itemExportEntity) {
    //        //Tìm hàng tồn trong kho ghi trong phiếu
    //        StockEntity stockEntity = stockRepository
    //            .findByIdAndIsActiveTrue(
    //                itemExportEntity.getStockId());
    //        if (stockEntity == null) {
    //            throw new CustomException(HttpStatus.NOT_FOUND, "stock.notfound");
    //        }
    //        //Trừ hàng hóa từ kho tồn trong phiếu
    //        stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - itemExportEntity.getActualQuantity());
    ////        stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
    ////            (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
    //        stockRepository.save(stockEntity);
    //    }

    /**
     * Sau khi duyệt phiếu xuất => chuyển hàng hóa về kho sản xuất
     * Trừ hàng hóa tồn, hàng khả dụng trong kho được điền trong phiếu
     * Cộng hàng hóa tồn, hàng hóa khả dụng trong kho sản xuất
     *
     * @param exportPackage
     */
    public void updateStockAfterApproveGdnMaterialV2(ExportItemLocationPackageEntity exportPackage) {
        GdnEntity gdnEntity = gdnRepository.findByGdnCodeAndIsActiveTrue(exportPackage.getGdnCode());
        ItemExportEntity exportItemV2Entity = itemExportRepository.findByIdAndIsActiveTrue(exportPackage.getExportItemId());
        Double itemQuantity = locationPackageRepository.findQuantityPerPackageByLocationPackage(exportPackage.getLocationPackageId());
        Double itemExportQuantity = itemQuantity * exportPackage.getExportPackageQuantity();
        //Tìm hàng tồn trong kho ghi trong phiếu
        StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
            exportItemV2Entity.getProductCode(),
            gdnEntity.getWarehouseCode()
        );
        if (stockEntity == null) {
            throw new CustomException(HttpStatus.NOT_FOUND, "stock.notfound");
        }
        //trừ hold
        //        stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() - exportPackage.getActualQuantity());
        //Trừ hàng hóa tồn trong kho được điền trong phiếu
        stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - itemExportQuantity);
        //        stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
        //            (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
        //Tìm hàng hóa tồn trong kho sản xuất
        StockEntity stockEntity2 = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
            exportItemV2Entity.getProductCode(),
            Constants.PRODUCTION_WAREHOUSE
        );
        //Kiểm tra tồn tại hàng hóa tồn trong kho sản xuất
        //Nếu tồn tại thì cộng tồn, Nếu không thì tạo mới
        if (stockEntity2 == null) {
            StockEntity.StockEntityBuilder stockBuilder = StockEntity.builder();
            stockBuilder
                .productCode(exportItemV2Entity.getProductCode())
                .itemName(exportItemV2Entity.getItemName())
                .warehouseCode(Constants.PRODUCTION_WAREHOUSE)
                .itemGroup(exportItemV2Entity.getItemGroupId())
                .description(exportItemV2Entity.getDescription())
                .uom(exportItemV2Entity.getUom())
                .remainQuantity(itemExportQuantity)
                .availableQuantity(itemExportQuantity)
                .holdQuantity(0D)
                .isActive(true);
            stockRepository.save(stockBuilder.build());
        } else {
            stockEntity2.setRemainQuantity(stockEntity2.getRemainQuantity() + itemExportQuantity);
            //            stockEntity2.setHoldQuantity(stockEntity2.getHoldQuantity() + itemExportQuantity);
            //            stockEntity2.setAvailableQuantity(stockEntity2.getRemainQuantity() -
            //                (stockEntity2.getHoldQuantity() > 0 ? stockEntity2.getHoldQuantity() : 0));
            stockRepository.save(stockEntity2);
        }
        stockRepository.save(stockEntity);
    }

    public void updateStockAfterApproveGdnMaterialV3(GdnEntity gdnEntity, ExportItemLocationPackageEntity exportPackage) {
        ItemExportEntity exportItemV2Entity = itemExportRepository.findByIdAndIsActiveTrue(exportPackage.getExportItemId());
        Double itemQuantity = locationPackageRepository.findQuantityPerPackageByLocationPackage(exportPackage.getLocationPackageId());
        Double itemExportQuantity = itemQuantity * exportPackage.getExportPackageQuantity();
        //Tìm hàng tồn trong kho ghi trong phiếu
        StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
            exportItemV2Entity.getProductCode(),
            gdnEntity.getWarehouseCode()
        );
        if (stockEntity == null) {
            throw new CustomException(HttpStatus.NOT_FOUND, "stock.notfound");
        }
        //trừ hold
        //        stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() - exportPackage.getActualQuantity());
        //Trừ hàng hóa tồn trong kho được điền trong phiếu
        stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - itemExportQuantity);
        //        stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
        //            (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
        //        //Tìm hàng hóa tồn trong kho sản xuất
        //        StockEntity stockEntity2 = stockRepository
        //            .findByProductCodeAndWarehouseCodeAndIsActiveTrue(
        //                exportItemV2Entity.getProductCode(), Constants.PRODUCTION_WAREHOUSE
        //            );
        //Kiểm tra tồn tại hàng hóa tồn trong kho sản xuất
        //Nếu tồn tại thì cộng tồn, Nếu không thì tạo mới
        //        if (stockEntity2 == null) {
        //            StockEntity.StockEntityBuilder stockBuilder = StockEntity.builder();
        //            stockBuilder
        //                .productCode(exportItemV2Entity.getProductCode())
        //                .itemName(exportItemV2Entity.getItemName())
        //                .warehouseCode(Constants.PRODUCTION_WAREHOUSE)
        //                .itemGroup(exportItemV2Entity.getItemGroup())
        //                .description(exportItemV2Entity.getDescription())
        //                .uom(exportItemV2Entity.getUom())
        //                .remainQuantity(itemExportQuantity)
        //                .availableQuantity(itemExportQuantity)
        //                .holdQuantity(0D)
        //                .isActive(true);
        //            stockRepository.save(stockBuilder.build());
        //        } else {
        //            stockEntity2.setRemainQuantity(stockEntity2.getRemainQuantity() + itemExportQuantity);
        ////            stockEntity2.setHoldQuantity(stockEntity2.getHoldQuantity() + itemExportQuantity);
        ////            stockEntity2.setAvailableQuantity(stockEntity2.getRemainQuantity() -
        ////                (stockEntity2.getHoldQuantity() > 0 ? stockEntity2.getHoldQuantity() : 0));
        //            stockRepository.save(stockEntity2);
        //        }
        stockRepository.save(stockEntity);
    }

    public void updateStockAfterApproveGdnV2(ExportItemLocationPackageEntity exportPackage) {
        GdnEntity gdnEntity = gdnRepository.findByGdnCodeAndIsActiveTrue(exportPackage.getGdnCode());
        ItemExportEntity exportItemV2Entity = itemExportRepository.findByIdAndIsActiveTrue(exportPackage.getExportItemId());
        Double itemQuantity = locationPackageRepository.findQuantityPerPackageByLocationPackage(exportPackage.getLocationPackageId());
        Double itemExportQuantity = itemQuantity * exportPackage.getExportPackageQuantity();
        //Tìm hàng tồn trong kho ghi trong phiếu
        StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
            exportItemV2Entity.getProductCode(),
            gdnEntity.getWarehouseCode()
        );
        if (stockEntity == null) {
            throw new CustomException(HttpStatus.NOT_FOUND, "stock.notfound");
        }
        //trừ hold
        //        stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() - itemExportQuantity);
        //Trừ hàng hóa từ kho tồn trong phiếu
        stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - itemExportQuantity);
        //        stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
        //            (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
        stockRepository.save(stockEntity);
    }

    public void updateStockAfterApproveGdnV3(GdnEntity gdnEntity, ExportItemLocationPackageEntity exportPackage) {
        ItemExportEntity exportItemV2Entity = itemExportRepository.findByIdAndIsActiveTrue(exportPackage.getExportItemId());
        Double itemQuantity = locationPackageRepository.findQuantityPerPackageByLocationPackage(exportPackage.getLocationPackageId());
        Double itemExportQuantity = itemQuantity * exportPackage.getExportPackageQuantity();
        //Tìm hàng tồn trong kho ghi trong phiếu
        StockEntity stockEntity = stockRepository.findByProductCodeAndWarehouseCodeAndIsActiveTrue(
            exportItemV2Entity.getProductCode(),
            gdnEntity.getWarehouseCode()
        );
        if (stockEntity == null) {
            throw new CustomException(HttpStatus.NOT_FOUND, "stock.notfound");
        }
        //trừ hold
        //        stockEntity.setHoldQuantity(stockEntity.getHoldQuantity() - itemExportQuantity);
        //Trừ hàng hóa từ kho tồn trong phiếu
        stockEntity.setRemainQuantity(stockEntity.getRemainQuantity() - itemExportQuantity);
        //        stockEntity.setAvailableQuantity(stockEntity.getRemainQuantity() -
        //            (stockEntity.getHoldQuantity() > 0 ? stockEntity.getHoldQuantity() : 0));
        stockRepository.save(stockEntity);
    }

    public ResponseEntity<?> getPhysicalStockDetailByProductCode(String productCode) {
        if (productCode == null) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.param");
        }
        List<StockDTO> result = stockCustomRepository.getStockListByLocationWarehouseAndProductCode(productCode);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success().data(result));
    }

    public ResponseEntity<?> getStockListByProductCode(PageFilterInput<StockDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<StockDTO> list = stockCustomRepository.getStockListByProductCode(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockDTO>>(list.getTotalElements()).success().data(list.getContent()));
    }

    public ResponseEntity<?> getStockReportMkv(StockReportFilter stockReportFilter) {
        List<StockDTO> stockDTOList = stockCustomRepository.getStockReportMkv(stockReportFilter);
        return exportExcel(stockDTOList);
    }

    public ResponseEntity<?> getRemainList() {
        List<StockDTO> stockDTOList = stockCustomRepository.getRemainList();
        return ResponseEntity.ok(new CommonResponse<>().success().data(stockDTOList));
    }

    public PageResponse<List<StockDTO>> getAllStockByPhysicalWarehouse(PageFilterInput<StockDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<StockDTO> list = stockCustomRepository.getAllStockByPhysicalWarehouse(filterInput, pageable);
        return new PageResponse<List<StockDTO>>(list.getTotalElements()).success().data(list.getContent());
    }

    private Map<String, Double> getRemainMap(List<String> productCodeList, List<String> locationWarehouseList) {
        return stockCustomRepository.getAllStockByPhysicalWarehouseForReport(productCodeList, locationWarehouseList);
    }

    /**
     * Lấy ra danh sách mong muốn để xuất báo cáo
     * Dựa vào điều kiện truyền vào, lọc ra danh sách nhập và xuất
     * ghép + sắp xếp danh sách rồi xuất
     *
     * @param stockDTO
     * @return
     */
    public ResponseEntity<?> getStockImportExportReport(StockDTO stockDTO) {
        PageFilterInput<StockDTO> filterInput = new PageFilterInput<>();
        filterInput.setFilter(stockDTO);
        filterInput.setPageSize(0);
        filterInput.setPageIndex(0);
        filterInput.setSortProperty("productCode");
        filterInput.setSortOrder("ASC");
        List<StockDTO> stockDtoListImport = itemCustomRepository
            .findStockImportHistoryByPhysicalWarehouse(filterInput, filterInput.getPageable())
            .getContent();
        List<StockDTO> stockDTOListExport = itemExportCustomRepository
            .findStockExportHistoryByPhysicalWarehouse(filterInput, filterInput.getPageable())
            .getContent();
        List<StockDTO> stockDTOList = Stream
            .concat(stockDtoListImport.stream(), stockDTOListExport.stream())
            .sorted(Comparator.comparing(StockDTO::getProductCode))
            .toList();
        String endDateStr = "", startDateStr = "";
        if (stockDTO.getStartDate() != null) {
            startDateStr = Utils.convertToddMMyyyy(stockDTO.getStartDate());
        }
        if (stockDTO.getEndDate() != null) {
            endDateStr = Utils.convertToddMMyyyy(stockDTO.getEndDate());
        }
        return exportImportExportHistoryExcel(
            stockDTOList,
            startDateStr,
            endDateStr,
            getRemainMap(stockDTO.getProductList(), stockDTO.getLocationWarehouseList())
        );
    }

    /**
     * Xuất báo cáo lịch sử tồn
     *
     * @param stockDTO
     * @return
     */
    public ResponseEntity<?> getStockListForReport(StockDTO stockDTO) {
        List<StockDTO> stockDTOList;
        Map<String, Double> remainMap;
        Instant startDate = Utils.startOfDay(stockDTO.getStartDate());
        String startDateStr = Utils.convertToddMMyyyy(startDate);
        Instant endDate;
        if (stockDTO.getEndDate() == null) {
            stockDTO.setEndDate(Instant.now());
        }
        endDate = Utils.endOfDay(stockDTO.getEndDate());

        String endDateStr = Utils.convertToddMMyyyy(endDate);
        if (endDate.equals(Instant.now()) || endDate.isAfter(Instant.now())) {
            //Lay map so luong ton hien tai
            remainMap = getRemainMap(stockDTO.getProductList(), stockDTO.getLocationWarehouseList());
        } else {
            //Lấy map lịch sử tồn kho theo ngày
            remainMap =
                stockCustomRepository.getStockHistoryLastPeriodForReport(
                    endDate,
                    stockDTO.getProductList(),
                    stockDTO.getLocationWarehouseList()
                );
        }
        //        Map<String, StockDTO> exportImportMap = stockCustomRepository.getImportExportMapForReport(startDate, endDate, stockDTO.getProductList(), stockDTO.getLocationWarehouseList());
        Map<String, Double> exportMap = stockCustomRepository.getExportMapForReport(
            startDate,
            endDate,
            stockDTO.getProductList(),
            stockDTO.getLocationWarehouseList()
        );
        Map<String, Double> importMap = stockCustomRepository.getImportMapForReport(
            startDate,
            endDate,
            stockDTO.getProductList(),
            stockDTO.getLocationWarehouseList()
        );
        stockDTOList =
            stockCustomRepository.getStockHistoryForReport(
                startDate,
                endDate,
                stockDTO.getProductList(),
                stockDTO.getLocationWarehouseList()
            );
        stockDTOList.forEach(foo -> {
            String uid = foo.getProductCode().concat("_").concat(foo.getWarehouseCode());
            //            StockDTO temp = exportImportMap.get(uid);
            //            if (temp == null) {
            //                foo.setTotalImportQuantity(0D);
            //                foo.setTotalExportQuantity(0D);
            //            } else {
            //                foo.setTotalImportQuantity(temp.getTotalImportQuantity() == null ? 0D : temp.getTotalImportQuantity());
            //                foo.setTotalExportQuantity(temp.getTotalExportQuantity() == null ? 0D : temp.getTotalExportQuantity());
            //            }
            //Map số lượng nhập
            if (importMap.get(uid) == null) {
                foo.setTotalImportQuantity(0D);
            } else {
                foo.setTotalImportQuantity(importMap.get(uid));
            }

            //Map số lượng xuất
            if (exportMap.get(uid) == null) {
                foo.setTotalExportQuantity(0D);
            } else {
                foo.setTotalExportQuantity(exportMap.get(uid));
            }

            foo.setRemainQuantity(remainMap.get(uid) == null ? 0D : remainMap.get(uid));
        });
        return exportStockExcelMks(stockDTOList, startDateStr, endDateStr);
    }

    public ResponseEntity<?> getStockExistsReport(StockReportEntityDTO stockReportEntityDTO) {
        Instant startDate = Utils.startOfDay(stockReportEntityDTO.getStartDate());
        Instant endDate = stockReportEntityDTO.getEndDate() == null
            ? Utils.endOfDay(Instant.now())
            : Utils.endOfDay(stockReportEntityDTO.getEndDate());

        String startDateStr = Utils.convertToddMMyyyy(startDate);
        String endDateStr = Utils.convertToddMMyyyy(endDate);

        List<Integer> itemGroupIds = stockReportEntityDTO.getItemGroupId();
        boolean isEmpty = itemGroupIds == null || itemGroupIds.isEmpty();

        List<Object[]> rawData = stockReportEntityRepository.getStockSummary(
            startDate,
            endDate,
            itemGroupIds,
            isEmpty,
            stockReportEntityDTO.getWarehouseCode()
        );

        List<StockReportEntityDTO> reportList = new ArrayList<>();

        for (Object[] row : rawData) {
            StockReportEntityDTO dto = new StockReportEntityDTO();
            dto.setItemCode((String) row[0]);
            dto.setItemName((String) row[1]);
            dto.setItemGroupName((String) row[2]);

            double openingStock = row[3] == null ? 0D : (Double) row[3];
            double inQuantity = row[4] == null ? 0D : (Double) row[4];
            double outQuantity = row[5] == null ? 0D : (Double) row[5];
            double closingStock = row[6] == null ? 0D : (Double) row[6];

            if (openingStock == 0D && inQuantity == 0D && outQuantity == 0D && closingStock == 0D) {
                continue;
            }

            dto.setOpeningStock(openingStock);
            dto.setInQuantity(inQuantity);
            dto.setOutQuantity(outQuantity);
            dto.setClosingStock(closingStock);

            dto.setWarehouseCode(stockReportEntityDTO.getWarehouseCode());
            dto.setStartDate(startDate);
            dto.setEndDate(endDate);

            reportList.add(dto);
        }


        return exportStockExcelReport(reportList, startDateStr, endDateStr);
    }

    public ResponseEntity<?> exportExcel(List<StockDTO> data) {
        Workbook workbook = new XSSFWorkbook();
        // Create a sheet
        Sheet sheet = workbook.createSheet("BCSX");
        // Defaul column size
        sheet.setDefaultColumnWidth(15);

        Row header = sheet.createRow((short) 0);

        // Init header style
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setWrapText(true);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        // Init font
        XSSFFont font = ((XSSFWorkbook) workbook).createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 11);
        font.setBold(true);
        // Header style add font
        headerStyle.setFont(font);

        Cell headerCell = header.createCell(0);
        headerCell.setCellValue("Mã hàng hóa");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(1);
        headerCell.setCellValue("Tên hàng hóa");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(2);
        headerCell.setCellValue("Mô tả hàng hóa");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(3);
        headerCell.setCellValue("Kho");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(4);
        headerCell.setCellValue("Nhóm hàng hóa");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(5);
        headerCell.setCellValue("Đơn vị tính");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(6);
        headerCell.setCellValue("Số lượng tồn kho hiện tại");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(7);
        headerCell.setCellValue("Số lượng khả dụng");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(8);
        headerCell.setCellValue("Tổng số lượng nhập kho");
        headerCell.setCellStyle(headerStyle);

        headerCell = header.createCell(9);
        headerCell.setCellValue("Tổng số lượng xuất kho");
        headerCell.setCellStyle(headerStyle);

        // Init cell style
        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        data.forEach(stockDTO -> {
            int index = data.indexOf(stockDTO);
            Row dataRow = sheet.createRow(index + 2);
            dataRow.setRowStyle(style);
            Cell generalData = dataRow.createCell(0);
            generalData.setCellValue(stockDTO.getProductCode());
            generalData = dataRow.createCell(1);
            generalData.setCellValue(stockDTO.getItemName());
            generalData = dataRow.createCell(2);
            generalData.setCellValue(stockDTO.getDescription());
            generalData = dataRow.createCell(3);
            generalData.setCellValue(stockDTO.getLocationWarehouseName());
            generalData = dataRow.createCell(4);
            generalData.setCellValue(stockDTO.getItemGroup() == null ? 0 : stockDTO.getItemGroup());
            generalData = dataRow.createCell(5);
            generalData.setCellValue(stockDTO.getUom());
            generalData = dataRow.createCell(6);
            generalData.setCellValue(stockDTO.getRemainQuantity() == null ? 0D : stockDTO.getRemainQuantity());
            generalData = dataRow.createCell(7);
            generalData.setCellValue(stockDTO.getAvailableQuantity() == null ? 0D : stockDTO.getAvailableQuantity());
            generalData = dataRow.createCell(8);
            generalData.setCellValue(stockDTO.getTotalImportQuantity() == null ? 0D : stockDTO.getTotalImportQuantity());
            generalData = dataRow.createCell(9);
            generalData.setCellValue(stockDTO.getTotalExportQuantity() == null ? 0D : stockDTO.getTotalExportQuantity());
        });

        // resize for 10 column
        sheet.autoSizeColumn(0, true);
        sheet.autoSizeColumn(1, true);
        sheet.autoSizeColumn(2, true);
        sheet.autoSizeColumn(3, true);
        sheet.autoSizeColumn(4, true);
        sheet.autoSizeColumn(5, true);
        sheet.autoSizeColumn(6, true);
        sheet.autoSizeColumn(7, true);
        sheet.autoSizeColumn(8, true);
        sheet.autoSizeColumn(9, true);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            workbook.write(outputStream);

            // Chuyển ByteArrayOutputStream thành một InputStream
            InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());

            // Tạo phản hồi HTTP để trả lại file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "BCSX.xlsx");

            return new ResponseEntity<>(new InputStreamResource(inputStream), headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý các ngoại lệ nếu có
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("500", e.getMessage(), false));
        }
    }

    public ResponseEntity<?> exportImportExportHistoryExcel(
        List<StockDTO> data,
        String startDate,
        String endDate,
        Map<String, Double> remainMap
    ) {
        Workbook workbook = new XSSFWorkbook();
        int index = 0;
        // Create a sheet
        Sheet sheet = workbook.createSheet("Báo cáo xuất nhập");
        // Defaul column size
        sheet.setDefaultColumnWidth(15);

        //Create font;
        Font headerFont = initHeaderFont(workbook);

        //Create titleStyle
        CellStyle cellTitleStyle = initTitleStyle(workbook);
        cellTitleStyle.setFont(headerFont);

        //Create header style
        CellStyle headerStyle = initHeaderStyle(workbook);
        headerStyle.setFont(headerFont);

        // Init cell style
        CellStyle style = initCellStyle(workbook);

        // Create header
        Row header = sheet.createRow((short) 0);
        header.setRowStyle(headerStyle);
        header.createCell(0).setCellValue("BÁO CÁO PHIẾU XUẤT, NHẬP KHO");
        header.getCell(0).setCellStyle(headerStyle);

        //Create Thời gian bắt đầu
        Row startTimeRow = sheet.createRow(1);
        Cell startTimeNameCell = startTimeRow.createCell(1);
        startTimeNameCell.setCellValue("Thời gian bắt đầu");
        Cell startTimeValueCell = startTimeRow.createCell(2);
        startTimeValueCell.setCellValue(startDate);

        //Create Thời gian kết thúc
        Row endTimeRow = sheet.createRow(2);
        Cell endTimeNameCell = endTimeRow.createCell(1);
        endTimeNameCell.setCellValue("Thời gian kết thúc");
        Cell endTimeValueCell = endTimeRow.createCell(2);
        endTimeValueCell.setCellValue(endDate);

        Row cellTitle = sheet.createRow(4);

        //        // Init font
        //        XSSFFont font = ((XSSFWorkbook) workbook).createFont();
        //        font.setFontName("Arial");
        //        font.setFontHeightInPoints((short) 11);
        //        font.setBold(true);
        // Header style add font

        Cell headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Mã hàng hóa");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Tên hàng hóa");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Mô tả hàng hóa");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Ngày phát sinh");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Kho");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Nhóm hàng hóa");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Đơn vị tính");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Tồn kho hiện tại");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Diễn giải");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Số phiếu nhập");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Loại nhập kho");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Số lượng thực nhập");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Số phiếu xuất");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Loại xuất kho");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Số lượng thực xuất");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        data.forEach(stockDTO -> {
            String uid;
            Row dataRow = sheet.createRow(data.indexOf(stockDTO) + cellTitle.getRowNum() + 1);
            Cell generalData = dataRow.createCell(0);
            generalData.setCellValue(stockDTO.getProductCode());
            generalData = dataRow.createCell(1);
            generalData.setCellValue(stockDTO.getItemName());
            generalData = dataRow.createCell(2);
            generalData.setCellValue(stockDTO.getDescription());
            generalData = dataRow.createCell(3);
            generalData.setCellValue(Utils.instantToLocalDate(stockDTO.getCreatedAt()).toString());
            generalData = dataRow.createCell(4);
            generalData.setCellValue(stockDTO.getWarehouseName());
            generalData = dataRow.createCell(5);
            generalData.setCellValue(stockDTO.getItemGroup() == null ? 0 : stockDTO.getItemGroup());
            generalData = dataRow.createCell(6);
            generalData.setCellValue(stockDTO.getUom());
            generalData = dataRow.createCell(7);
            uid = stockDTO.getProductCode().concat("_").concat(stockDTO.getWarehouseCode());
            generalData.setCellValue(remainMap.get(uid) == null ? 0D : remainMap.get(uid));
            generalData = dataRow.createCell(8);
            if (stockDTO.getImportType() != null) {
                generalData.setCellValue("Nhập");
                generalData = dataRow.createCell(10);
                generalData.setCellValue(Constants.IMPORT_TYPE.get(stockDTO.getImportType()));
                generalData = dataRow.createCell(11);
                generalData.setCellValue(stockDTO.getImportQuantity());
            } else {
                generalData.setCellValue("Xuất");
                generalData = dataRow.createCell(13);
                generalData.setCellValue(Constants.EXPORT_TYPE.get(stockDTO.getExportType()));
                generalData = dataRow.createCell(14);
                generalData.setCellValue(stockDTO.getExportQuantity());
            }
            generalData = dataRow.createCell(9);
            generalData.setCellValue(stockDTO.getGrnCode());
            generalData = dataRow.createCell(12);
            generalData.setCellValue(stockDTO.getGdnCode());
        });

        //Auto size and style all column
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, index - 1));
        for (int i = 0; i < index; i++) {
            sheet.autoSizeColumn(i);
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            //            FileOutputStream out = new FileOutputStream(new File("D:/testXuatNhap.xlsx"));
            //            workbook.write(out);
            // Ghi workbook vào ByteArrayOutputStream
            workbook.write(outputStream);

            // Chuyển ByteArrayOutputStream thành một InputStream
            InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());

            // Tạo phản hồi HTTP để trả lại file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "BCSX.xlsx");

            // Trả lại InputStream dưới dạng một InputStreamResource
            // InputStreamResource giúp Spring xử lý và trả về dữ liệu file
            return new ResponseEntity<>(new InputStreamResource(inputStream), headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý các ngoại lệ nếu có
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("500", e.getMessage(), false));
        }
    }

    public ResponseEntity<?> exportStockExcelMks(List<StockDTO> data, String startDate, String endDate) {
        Workbook workbook = new XSSFWorkbook();
        int index = 0;
        // Create a sheet
        Sheet sheet = workbook.createSheet("Báo cáo tồn kho");
        // Defaul column size
        sheet.setDefaultColumnWidth(15);

        //Create font;
        Font headerFont = initHeaderFont(workbook);

        //Create titleStyle
        CellStyle cellTitleStyle = initTitleStyle(workbook);
        cellTitleStyle.setFont(headerFont);

        //Create header style
        CellStyle headerStyle = initHeaderStyle(workbook);
        headerStyle.setFont(headerFont);

        // Init cell style
        CellStyle style = initCellStyle(workbook);

        // Create header
        Row header = sheet.createRow((short) 0);
        header.setRowStyle(headerStyle);
        header.createCell(0).setCellValue("BÁO CÁO TỒN KHO");
        header.getCell(0).setCellStyle(headerStyle);

        //Create Thời gian bắt đầu
        Row startTimeRow = sheet.createRow(1);
        Cell startTimeNameCell = startTimeRow.createCell(1);
        startTimeNameCell.setCellValue("Thời gian bắt đầu");
        Cell startTimeValueCell = startTimeRow.createCell(2);
        startTimeValueCell.setCellValue(startDate);

        //Create Thời gian kết thúc
        Row endTimeRow = sheet.createRow(2);
        Cell endTimeNameCell = endTimeRow.createCell(1);
        endTimeNameCell.setCellValue("Thời gian kết thúc");
        Cell endTimeValueCell = endTimeRow.createCell(2);
        endTimeValueCell.setCellValue(endDate);

        Row cellTitle = sheet.createRow(4);

        Cell headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("STT");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Mã hàng hóa");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Tên hàng hóa");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Kho");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Tồn đầu kỳ");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Tổng nhập");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Tổng xuất");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        headerCell = cellTitle.createCell(index);
        headerCell.setCellValue("Tồn kho hiện tại");
        headerCell.setCellStyle(cellTitleStyle);
        index++;

        data.forEach(stockDTO -> {
            Row dataRow = sheet.createRow(data.indexOf(stockDTO) + cellTitle.getRowNum() + 1);
            Cell generalData = dataRow.createCell(0);
            generalData.setCellValue(data.indexOf(stockDTO) + 1);
            generalData = dataRow.createCell(1);
            generalData.setCellValue(stockDTO.getProductCode());
            generalData = dataRow.createCell(2);
            generalData.setCellValue(stockDTO.getItemName());
            generalData = dataRow.createCell(3);
            generalData.setCellValue(stockDTO.getWarehouseName());
            generalData = dataRow.createCell(4);
            generalData.setCellValue(stockDTO.getRemainFirstPeriod());
            generalData = dataRow.createCell(5);
            generalData.setCellValue(stockDTO.getTotalImportQuantity());
            generalData = dataRow.createCell(6);
            generalData.setCellValue(stockDTO.getTotalExportQuantity());
            generalData = dataRow.createCell(7);
            generalData.setCellValue(stockDTO.getRemainQuantity());
        });
        // Set chiều rộng riêng cho cột STT (cột 0)
        sheet.setColumnWidth(0, 2000);

        // Gộp ô tiêu đề báo cáo
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, index - 1));

        // Auto-size cho các cột còn lại, trừ cột STT
        for (int i = 1; i < index; i++) {
            sheet.autoSizeColumn(i);
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            //            FileOutputStream out = new FileOutputStream(new File("D:/testTon.xlsx"));
            //            workbook.write(out);
            // Ghi workbook vào ByteArrayOutputStream
            workbook.write(outputStream);

            // Chuyển ByteArrayOutputStream thành một InputStream
            InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());

            // Tạo phản hồi HTTP để trả lại file
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "BCSX.xlsx");

            // Trả lại InputStream dưới dạng một InputStreamResource
            // InputStreamResource giúp Spring xử lý và trả về dữ liệu file
            return new ResponseEntity<>(new InputStreamResource(inputStream), headers, HttpStatus.OK);
        } catch (Exception e) {
            // Xử lý các ngoại lệ nếu có
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("500", e.getMessage(), false));
        }
    }

    public ResponseEntity<?> exportStockExcelReport(List<StockReportEntityDTO> data, String startDate, String endDate) {
        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Báo cáo tồn kho");

        try {
            InputStream logoStream = getClass().getResourceAsStream("/img/logo.png");
            if (logoStream == null) throw new RuntimeException("Không tìm thấy logo.png!");
            byte[] logoBytes = logoStream.readAllBytes();
            logoStream.close();

            int pictureIdx = workbook.addPicture(logoBytes, Workbook.PICTURE_TYPE_PNG);
            CreationHelper helper = workbook.getCreationHelper();
            Drawing<?> drawing = sheet.createDrawingPatriarch();
            ClientAnchor anchor = helper.createClientAnchor();
            anchor.setCol1(0); anchor.setRow1(0);
            anchor.setCol2(2); anchor.setRow2(4);
            anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
            drawing.createPicture(anchor, pictureIdx);
        } catch (Exception e) {
            e.printStackTrace();
        }

        sheet.setColumnWidth(0, 10 * 256);
        sheet.setColumnWidth(1, 20 * 256);
        sheet.setColumnWidth(2, 55 * 256);
        sheet.setColumnWidth(3, 25 * 256);
        sheet.setColumnWidth(4, 15 * 256);
        sheet.setColumnWidth(5, 15 * 256);
        sheet.setColumnWidth(6, 15 * 256);
        sheet.setColumnWidth(7, 20 * 256);

        Font headerFont = initHeaderFont(workbook);
        CellStyle titleStyle = initTitleStyle(workbook);
        titleStyle.setFont(headerFont);
        CellStyle headerStyle = initHeaderStyle(workbook);
        headerStyle.setFont(headerFont);

        CellStyle centerStyle = workbook.createCellStyle();
        centerStyle.setAlignment(HorizontalAlignment.CENTER);
        centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        CellStyle numericStyle = workbook.createCellStyle();
        numericStyle.setAlignment(HorizontalAlignment.RIGHT);
        numericStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        Row header = sheet.createRow(4);
        Cell titleCell = header.createCell(0);
        titleCell.setCellValue("BÁO CÁO TỒN KHO");
        titleCell.setCellStyle(headerStyle);

        Row companyRow = sheet.createRow(6);
        companyRow.createCell(0).setCellValue("CÔNG TY CỔ PHẦN THÔNG MINH MK");

        Row addressRow = sheet.createRow(7);
        addressRow.createCell(0).setCellValue("KCN.Quang Minh, TT.Quang Minh, H.Mê Linh, TP.Hà Nội, Việt Nam");

        Row warehouseRow = sheet.createRow(8);
        warehouseRow.createCell(1).setCellValue("Mã kho:");
        warehouseRow
            .createCell(2)
            .setCellValue(
                data != null && !data.isEmpty() && data.get(0).getWarehouseCode() != null ? data.get(0).getWarehouseCode() : "N/A"
            );

        Row startTimeRow = sheet.createRow(9);
        startTimeRow.createCell(1).setCellValue("Thời gian bắt đầu:");
        startTimeRow.createCell(2).setCellValue(startDate);

        Row endTimeRow = sheet.createRow(10);
        endTimeRow.createCell(1).setCellValue("Thời gian kết thúc:");
        endTimeRow.createCell(2).setCellValue(endDate);

        Row headerRow = sheet.createRow(11);
        String[] headers = { "STT", "ItemCode", "ItemName", "ItemGroupName", "Tồn đầu kỳ", "Tổng nhập", "Tổng xuất", "Tồn kho cuối kỳ" };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(titleStyle);
        }

        // ======= BẮT ĐẦU GHI DỮ LIỆU SAU HEADER =======
        int rowNum = 12;
        int stt = 1;
        int rowIdx = stt + 1;

        // Sắp xếp theo itemGroupName
        data.sort(Comparator.comparing(StockReportEntityDTO::getItemGroupName, Comparator.nullsLast(String::compareToIgnoreCase)));

        String previousGroup = null;

        for (StockReportEntityDTO dto : data) {
            String currentGroup = dto.getItemGroupName();

            if (previousGroup != null && !previousGroup.equalsIgnoreCase(currentGroup)) {
                rowNum++; // Chèn dòng trắng giữa các nhóm khác nhau
            }

            previousGroup = currentGroup;

            Row row = sheet.createRow(rowNum++);
            int col = 0;

            Cell cell = row.createCell(col++);
            cell.setCellValue(stt++);
            cell.setCellStyle(centerStyle);

            cell = row.createCell(col++);
            cell.setCellValue(dto.getItemCode() != null ? dto.getItemCode() : "");
            cell.setCellStyle(centerStyle);

            cell = row.createCell(col++);
            cell.setCellValue(dto.getItemName() != null ? dto.getItemName() : "");
            cell.setCellStyle(centerStyle);

            cell = row.createCell(col++);
            cell.setCellValue(dto.getItemGroupName() != null ? dto.getItemGroupName() : "");
            cell.setCellStyle(centerStyle);

            cell = row.createCell(col++);
            cell.setCellValue(dto.getOpeningStock() != null ? dto.getOpeningStock() : 0D);
            cell.setCellStyle(numericStyle);

            cell = row.createCell(col++);
            cell.setCellValue(dto.getInQuantity() != null ? dto.getInQuantity() : 0D);
            cell.setCellStyle(numericStyle);

            cell = row.createCell(col++);
            cell.setCellValue(dto.getOutQuantity() != null ? dto.getOutQuantity() : 0D);
            cell.setCellStyle(numericStyle);

            cell = row.createCell(col++);
            cell.setCellValue(dto.getClosingStock() != null ? dto.getClosingStock() : 0D);
            cell.setCellStyle(numericStyle);
        }

        sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, headers.length - 1));

        int sigStart = rowNum + 2;

        int colLeftStart = 0, colLeftEnd = 3;
        int colRightStart = 4, colRightEnd = 7;

        for (int i = 0; i < 4; i++) {
            if (sheet.getRow(sigStart + i) == null) {
                sheet.createRow(sigStart + i);
            }
            sheet.addMergedRegion(new CellRangeAddress(sigStart + i, sigStart + i, colLeftStart, colLeftEnd));
            sheet.addMergedRegion(new CellRangeAddress(sigStart + i, sigStart + i, colRightStart, colRightEnd));
        }

        CellStyle centerBold = workbook.createCellStyle();
        Font boldFont = workbook.createFont();
        boldFont.setBold(true);
        boldFont.setFontHeightInPoints((short) 12);
        centerBold.setFont(boldFont);
        centerBold.setAlignment(HorizontalAlignment.CENTER);

        CellStyle centerNormal = workbook.createCellStyle();
        centerNormal.setAlignment(HorizontalAlignment.CENTER);

        CellStyle dateStyle = workbook.createCellStyle();
        Font dateFont = workbook.createFont();
        dateFont.setItalic(true);
        dateFont.setFontHeightInPoints((short) 12);
        dateStyle.setFont(dateFont);
        dateStyle.setAlignment(HorizontalAlignment.RIGHT);

        Row row1 = sheet.getRow(sigStart);
        Cell rightDate = row1.createCell(colRightStart);
        rightDate.setCellValue("..., ngày ... tháng ... năm ...");
        rightDate.setCellStyle(dateStyle);

        Row row2 = sheet.getRow(sigStart + 1);
        Cell leftTitle = row2.createCell(colLeftStart);
        leftTitle.setCellValue("Thủ kho");
        leftTitle.setCellStyle(centerBold);

        Cell rightTitle = row2.createCell(colRightStart);
        rightTitle.setCellValue("Giám đốc");
        rightTitle.setCellStyle(centerBold);

        Row row3 = sheet.getRow(sigStart + 2);
        row3.setHeightInPoints(50);

        Row row4 = sheet.getRow(sigStart + 3);
        Cell leftNote = row4.createCell(colLeftStart);
        leftNote.setCellValue("(Ký, ghi rõ họ tên)");
        leftNote.setCellStyle(centerNormal);

        Cell rightNote = row4.createCell(colRightStart);
        rightNote.setCellValue("(Ký, ghi rõ họ tên)");
        rightNote.setCellStyle(centerNormal);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            workbook.write(outputStream);
            InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());

            HttpHeaders headersHttp = new HttpHeaders();
            headersHttp.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headersHttp.setContentDispositionFormData("attachment", "BCTReport.xlsx");

            return new ResponseEntity<>(new InputStreamResource(inputStream), headersHttp, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CommonResponse<>().result("500", e.getMessage(), false));
        }
    }

    public ResponseEntity<CommonResponse> getAllV2(PageFilterInput<StockLocationDTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());

        Page<StockLocationDTO> result = stockCustomRepository.getAllV2(input, pageable);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockLocationDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<CommonResponse> getAllV3(PageFilterInput<StockLocationDTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());
        QStockLocationEntity qStockLocationEntity = QStockLocationEntity.stockLocationEntity;

        JPAQuery<StockLocationDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QStockLocationDTO(
                    qStockLocationEntity.id,
                    qStockLocationEntity.warehouseCode,
                    qStockLocationEntity.warehouseName,
                    qStockLocationEntity.itemCode,
                    qStockLocationEntity.itemName,
                    qStockLocationEntity.itemGroup,
                    qStockLocationEntity.stockLocationQuantity.sum(),
                    qStockLocationEntity.uom,
                    qStockLocationEntity.itemCode,
                    qStockLocationEntity.stockLocationQuantity.sum(),
                    qStockLocationEntity.description
                )
            )
            .from(qStockLocationEntity)
            .where(qStockLocationEntity.stockLocationQuantity.isNotNull().and(qStockLocationEntity.stockLocationQuantity.gt(0)))
            .groupBy(qStockLocationEntity.warehouseCode, qStockLocationEntity.itemCode);

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (pageable.isPaged()) {
            query = query.limit(pageable.getPageSize()).offset(pageable.getOffset());
        }
        booleanBuilder.and(qStockLocationEntity.isActive.eq(true));

        if (!input.getCommon().isEmpty()) {
            String common = input.getCommon();
            booleanBuilder
                .and(qStockLocationEntity.itemCode.equalsIgnoreCase(common))
                .or(qStockLocationEntity.itemName.equalsIgnoreCase(common))
                .or(qStockLocationEntity.warehouseCode.equalsIgnoreCase(common))
                .or(qStockLocationEntity.warehouseName.equalsIgnoreCase(common));
        }

        if (!StringUtils.isEmpty(input.getFilter().getItemCode())) {
            booleanBuilder.and(qStockLocationEntity.itemCode.eq(input.getFilter().getItemCode()));
        }

        if (!StringUtils.isEmpty(input.getFilter().getItemName())) {
            booleanBuilder.and(qStockLocationEntity.itemName.eq(input.getFilter().getItemName()));
        }

        if (!StringUtils.isEmpty(input.getFilter().getWarehouseCode())) {
            booleanBuilder.and(qStockLocationEntity.warehouseCode.eq(input.getFilter().getWarehouseCode()));
        }

        if (!StringUtils.isEmpty(input.getFilter().getWarehouseName())) {
            booleanBuilder.and(qStockLocationEntity.warehouseName.eq(input.getFilter().getWarehouseName()));
        }

        if (!io.micrometer.common.util.StringUtils.isEmpty(input.getSortProperty())) {
            Path<Object> fieldPath = Expressions.path(Object.class, qStockLocationEntity, input.getSortProperty());

            if (input.getSortOrder().equalsIgnoreCase("ASC")) {
                query.orderBy(new OrderSpecifier(Order.ASC, fieldPath));
            } else {
                query.orderBy(new OrderSpecifier(Order.DESC, fieldPath));
            }
        }

        query.where(booleanBuilder);
        List<StockLocationDTO> result = query.fetch();

        StringExpression groupKey = Expressions.stringTemplate(
            "CONCAT({0}, '-', {1})",
            qStockLocationEntity.warehouseCode,
            qStockLocationEntity.itemCode
        );

        long total = new JPAQueryFactory(entityManager)
            .select(groupKey.countDistinct())
            .from(qStockLocationEntity)
            .where(booleanBuilder)
            .fetchOne();

        return ResponseEntity.status(HttpStatus.OK).body(new PageResponse<List<StockLocationDTO>>(query.fetchCount()).success().data(result));
    }

    public ResponseEntity<CommonResponse> listStockByWarehouseCode(PageFilterInput<StockLocationDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());

        Page<StockLocationDTO> result = stockCustomRepository.getAllByWarehouseCode(filterInput, pageable);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockLocationDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    /**
     * cellTitle style
     *
     * @return
     */
    private CellStyle initTitleStyle(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setWrapText(true);
        cellStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        return cellStyle;
    }

    /**
     * header style
     *
     * @return
     */
    private CellStyle initHeaderStyle(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setWrapText(true);
        cellStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        return cellStyle;
    }

    /**
     * cell style
     *
     * @return
     */
    private CellStyle initCellStyle(Workbook workbook) {
        // Init cell cellStyle
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setWrapText(true);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        return cellStyle;
    }

    /**
     * header font
     *
     * @return
     */
    private Font initHeaderFont(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.DARK_BLUE.getIndex());
        return font;
    }

    public CommonResponse getStocklocation(StockLocationRequest stockLocationRequest) {

        QItemEntity qItemEntity = QItemEntity.itemEntity;
        QPackageEntity qPackageEntity = QPackageEntity.packageEntity;
        QItemExportEntity qItemExportEntity = QItemExportEntity.itemExportEntity;
        QLocationExportItemEntity qLocationExportItemEntity = QLocationExportItemEntity.locationExportItemEntity;

        List<ListLocationDTO> locations = stockLocationRepository.findLocationsByWarehouseAndItem(
            stockLocationRequest.getWarehouseCode(),
            stockLocationRequest.getItemCode()
        );

        Optional<StockLocationEntity> optionalEntity = stockLocationRepository.findFirstByWarehouseCodeAndItemCode(
            stockLocationRequest.getWarehouseCode(),
            stockLocationRequest.getItemCode()
        );

        double totalStockQuantity = locations
            .stream()
            .mapToDouble(loc -> loc.getStockLocationQuantity() != null ? loc.getStockLocationQuantity() : 0.0)
            .sum();

        List<GrnLocationDTO> grnLocationList = new ArrayList<>();
        JPAQuery<GrnLocationDTO> queryGrn = new JPAQuery<>(entityManager);
        queryGrn.select(
            new QGrnLocationDTO(
                qItemEntity.grnCode,
                qPackageEntity.locationCode,
                qPackageEntity.locationName,
                qPackageEntity.packageQuantity,
                qPackageEntity.itemQuantity,
                qPackageEntity.itemQuantity.multiply(qPackageEntity.packageQuantity.doubleValue())
            )
        )
            .from(qItemEntity)
            .join(qPackageEntity)
            .on(qPackageEntity.grnCode.eq(qItemEntity.grnCode))
            ;

        BooleanBuilder builderGrn = new BooleanBuilder();
        builderGrn.and(qItemEntity.productCode.eq(stockLocationRequest.getItemCode().trim()));
        builderGrn.and(qItemEntity.warehouseCode.eq(stockLocationRequest.getWarehouseCode().trim()));

        grnLocationList = queryGrn.where(builderGrn).fetch();

        List<GdnLocationDTO> gdnLocationList = new ArrayList<>();
        JPAQuery<GdnLocationDTO> queryGdn = new JPAQuery<>(entityManager);
        queryGdn.select(
                new QGdnLocationDTO(
                    qItemExportEntity.gdnCode,
                    qLocationExportItemEntity.locationCode,
                    qLocationExportItemEntity.locationName,
                    qLocationExportItemEntity.packageQuantity,
                    qLocationExportItemEntity.itemQuantity,
                    qLocationExportItemEntity.itemQuantity.multiply(qLocationExportItemEntity.packageQuantity.doubleValue())
                )
            )
            .from(qItemExportEntity)
            .join(qLocationExportItemEntity)
            .on(qLocationExportItemEntity.gdnCode.eq(qItemExportEntity.gdnCode))
        ;

        BooleanBuilder builderGdn = new BooleanBuilder();
        builderGdn.and(qItemExportEntity.itemCode.eq(stockLocationRequest.getItemCode().trim()));
        builderGdn.and(qItemExportEntity.warehouseCode.eq(stockLocationRequest.getWarehouseCode().trim()));

        gdnLocationList = queryGdn.where(builderGdn).fetch();

        StockLocationDTO dto = new StockLocationDTO();
        dto.setWarehouseCode(stockLocationRequest.getWarehouseCode());
        dto.setWarehouseName(optionalEntity.map(StockLocationEntity::getWarehouseName).orElse("N/A"));
        dto.setTotalStockQuantity(totalStockQuantity);
        dto.setLocations(locations);
        dto.setGrnLocationList(grnLocationList);
        dto.setGdnLocationList(gdnLocationList);

        return new CommonResponse<>().success().data(dto);
    }

}
