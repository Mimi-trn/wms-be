package com.facenet.wms.service;

import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.domain.StockEntity;
import com.facenet.wms.domain.StockLocationEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.*;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.DateRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.mapper.LocationMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Utils;
import com.nimbusds.jose.shaded.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@EnableAsync
public class DashboardService {
    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);
    @Autowired
    GdnRepository gdnRepository;
    @Autowired
    GrnRepository grnRepository;
    @Autowired
    ExportRequestRepository exportRequestRepository;
    @Autowired
    ImportRequestRepository importRequestRepository;
    @Autowired
    StockRepository stockRepository;
    @Autowired
    StockCustomRepositorty stockCustomRepositorty;
    @Autowired
    LocationRepository locationRepository;
    @Autowired
    LocationMapper locationMapper;
    @Autowired
    private ItemGroupRepository itemGroupRepository;
    @Autowired
    private StockLocationRepository stockLocationRepository;

    public CommonResponse getInfo(DateRequest dateRequest) {
        Instant startAt = Utils.startOfDay(dateRequest.getStartAt());
        Instant endAt = Utils.endOfDay(dateRequest.getEndAt());
        DashboardDTO dashboardDTO = new DashboardDTO();
        dashboardDTO.setGdn(gdnRepository.countAll(startAt, endAt));
        dashboardDTO.setGrn(grnRepository.countAll(startAt, endAt));
        dashboardDTO.setExportRequest(exportRequestRepository.countAll(startAt, endAt));
        dashboardDTO.setImportRequest(importRequestRepository.countAll(startAt, endAt));
        // tổng giá trị hàng mỗi kho
        List<LocationDTO> totalPriceList = new ArrayList<>();
        for (LocationDTO l : locationRepository.getTotalPrice().getContent()) {
            LocationEntity  locationEntity = locationRepository.findById(l.getStoreId()).orElse(null);
            LocationDTO locationDTO = locationMapper.toDto(locationEntity);
            locationDTO.setTotalPrice(l.getTotalPrice());
            totalPriceList.add(locationDTO);
        }
        totalPriceList.sort(Comparator.comparing(LocationDTO::getTotalPrice));
        dashboardDTO.setTotalPriceList(totalPriceList);
        //tổng số hàng lỗi từng loại
        List<StockDTO> failGoodsList = new ArrayList<>();
        for (StockEntity s : stockRepository.findAllByWarehouseCodeIgnoreCaseAndIsActiveTrueOrderByRemainQuantityDesc(Constants.BROKEN_WAREHOUSE)) {// Kho NG
            StockDTO stockDTO = new StockDTO(
                s.getId(),
                s.getProductCode(),
                s.getItemName(),
                null,
                s.getWarehouseCode(),
                null,
                s.getItemGroup(),
                s.getDescription(),
                s.getUom(),
                null,
                s.getRemainQuantity(),
                null,
                null
            );
            failGoodsList.add(stockDTO);
        }
        dashboardDTO.setFailGoodsList(failGoodsList.subList(0, Math.min(10, failGoodsList.size())));
        return new CommonResponse<>().data(dashboardDTO).success();
    }
    public CommonResponse getStock(PageFilterInput<StockAtDashboardDTO> input) {
        Pageable pageable = input.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(input.getPageIndex(), input.getPageSize());
        Page<StockAtDashboardDTO> page = stockCustomRepositorty.getStockForDashboard(input, pageable);
        for (StockAtDashboardDTO s : page.getContent()) {
            if (s.getId()!= null && s.getExpiredDate()!= null && s.getExpiredDate().isBefore(Utils.startOfDay(Instant.now()))) {
                s.setNotificationStatus(1);
            } else if (s.getId()!= null && s.getExpiredDate()!= null) {
                s.setNotificationStatus(2);
            }
        }
        return new PageResponse().data(page.getContent()).dataCount(page.getTotalElements()).success();
    }
public List<String> getInventoryWarning(){
    List<StockEntity> stockEntityList = stockRepository.findAllByRemainQuantityLessThanMinQuantity();
    List<String> result = new ArrayList<>();
    for (StockEntity s : stockEntityList) {
        DashboardWarningDTO dashboardWarningDTO = new DashboardWarningDTO(
            "warningCode",
            Instant.now().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString(),
            "Hàng hóa " + s.getProductCode() + " đang dưới mức tối thiểu " + s.getMinQuantity() + ". Vui lòng kiểm tra và xử lý.",
            false,
            1
        );
        result.add(new Gson().toJson(dashboardWarningDTO));
    }
    return result;
}
    public List<String> getExpirationWarning(){
        List<String> result = new ArrayList<>();
        StockAtDashboardDTO stockAtDashboardDTO = new StockAtDashboardDTO();
        PageFilterInput<StockAtDashboardDTO> input = new PageFilterInput<>();
        input.setFilter(stockAtDashboardDTO);
        input.getFilter().setExpiredDate(Utils.startOfDay(Instant.now()).minus(Duration.ofDays(14)));
        Page<StockAtDashboardDTO> page = stockCustomRepositorty.getStockForDashboard(input, Pageable.unpaged());
        for (StockAtDashboardDTO s : page.getContent()) {
            if (s.getExpiredDate().isBefore(Utils.startOfDay(Instant.now()))) {
                DashboardWarningDTO dashboardWarningDTO = new DashboardWarningDTO(
                    "warningCode",
                    Instant.now().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString(),
                    "Hàng hóa " + s.getProductCode() + " sắp hết hạn vào ngày " + Utils.instantToLocalDate(s.getExpiredDate()) + ". Vui lòng kiểm tra và xử lý.",
                    false,
                    1
                );
                result.add(new Gson().toJson(dashboardWarningDTO));
            } else {
                DashboardWarningDTO dashboardWarningDTO = new DashboardWarningDTO(
                    "warningCode",
                    Instant.now().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString(),
                    "Hàng hóa " + s.getProductCode() + " đã quá hạn vào ngày " + Utils.instantToLocalDate(s.getExpiredDate()) + ". Vui lòng kiểm tra và xử lý.",
                    false,
                    1
                );
                result.add(new Gson().toJson(dashboardWarningDTO));
            }
        }
        return result;
    }
    public List<String> getWarning(){
        List<String> expirationWarningList = getExpirationWarning();
        List<String> inventoryWarningList = getInventoryWarning();
        List<String> result = new ArrayList<>();
        result.addAll(expirationWarningList);
        result.addAll(inventoryWarningList);
        return result;
    }

    public ResponseEntity<?> getItem() {
        List<StockLocationEntity> itemGroupEntityList = stockLocationRepository.findAll();
        List<StockLocationEntity> resultList = itemGroupEntityList.stream()
            .collect(Collectors.groupingBy(
                StockLocationEntity::getItemGroup,
                Collectors.summarizingDouble(StockLocationEntity::getStockLocationQuantity)
            ))
            .entrySet()
            .stream()
            .map(e -> {
                StockLocationEntity entity = new StockLocationEntity();
                entity.setItemGroup(e.getKey());
                entity.setTotalStockQuantity(e.getValue().getSum());
                return entity;
            })
            .collect(Collectors.toList());

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true).data(resultList)
        );
    }
}
