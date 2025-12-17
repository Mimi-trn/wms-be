package com.facenet.wms.web.rest;

import com.facenet.wms.service.DashboardService;
import com.facenet.wms.service.WarningService;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.DateRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.nimbusds.jose.shaded.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(path = "/api")
public class DashboardResource {
    @Autowired
    DashboardService dashboardService;
    @Autowired
    WarningService warningService;

    @PostMapping("/dashboard/info")
    public CommonResponse getInfo(@RequestBody DateRequest dateRequest) {
        return dashboardService.getInfo(dateRequest);
    }
    @PostMapping("/dashboard/item-list")
    public CommonResponse getStock(@RequestBody PageFilterInput<StockAtDashboardDTO> input) {
        return dashboardService.getStock(input);
    }

    @GetMapping("/dashboard/item-group")
    public ResponseEntity<?> getItem() {
        return dashboardService.getItem();
    }

    @GetMapping(value = "/dashboard/warning", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sendWarning() {
        return Flux.interval(Duration.ofMillis(0), Duration.ofHours(6))
            .concatMap(sequence -> Flux.fromIterable(warningService.getWarningForDashboard()))
            .map(info -> info);
    }
    @GetMapping(value = "/dashboard/warning/v2", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sendWarningv2() {
        PageFilterInput input = new PageFilterInput();
        input.setPageIndex(0);
        input.setPageSize(0);
        WarningDTO warningDTO = new WarningDTO();
        warningDTO.setCreatedAt(Instant.now());
        input.setFilter(warningDTO);
        List<WarningDTO> list = (List<WarningDTO>) warningService.getWarningList(input).getData();
        List<String> list1 = new ArrayList<>();
        list.forEach(item -> {
            DashboardWarningDTO dto = new DashboardWarningDTO();
            dto.setWarningCode(item.getWarningCode());
            dto.setWarningTime(item.getCreatedAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString());
            dto.setMessage(item.getContent());
            dto.setType(item.getWarningType());
            dto.setIsRead(item.getIsRead());
            list1.add(new Gson().toJson(dto));
        });
        return Flux.interval(Duration.ofMillis(0), Duration.ofHours(6))
            .concatMap(sequence -> Flux.fromIterable(list1)).map(info -> info);
    }
    @GetMapping(value = "/dashboard/warning/test")
    public CommonResponse sendWarningTest() {
        return new CommonResponse().data(warningService.getWarningForDashboard()).success();
    }
    @PostMapping(value = "/warning/warning-list")
    public CommonResponse getWarningList(@RequestBody PageFilterInput<WarningDTO> input) {
        return warningService.getWarningList(input);
    }

    @PostMapping(value = "/warning/warning-list/now")
    public CommonResponse getWarningListNow(@RequestBody PageFilterInput<WarningDTO> input) {
        return warningService.getWarningListNow(input);
    }

    @GetMapping(value = "/warning")
    public CommonResponse readWarningList(@RequestParam("warningId") Integer id) {
        return warningService.readWarning(id);
    }
    @PostMapping(value = "/warning/configuration")
    public CommonResponse config(@RequestBody WarningConfigurationInfoDTO warningConfigurationInfoDTO) {
        return warningService.configWarning(warningConfigurationInfoDTO).success();
    }
    @GetMapping(value = "/warning/configuration")
    public CommonResponse getConfigurationInfo() {
        return new CommonResponse<>().data(
            new WarningConfigurationInfoDTO(
                WarningService.emailWarning,
                WarningService.systemWarning,
                WarningService.inventoryWarning,
                WarningService.expirationWarning,
                WarningService.soonExpirationWarning,
                WarningService.lessThanMinQuantityInventoryWarning,
                WarningService.lessThanDefiniteQuantityInventoryWarning,
                WarningService.warningQuantity,
                WarningService.duration,
                WarningService.durationType
            )
        ).success();
    }

    @PostMapping(value = "/dashboard/billQuantity")
    public ResponseEntity<?> billQuantity(@RequestBody BillQuantityDTO dto) {
        return warningService.billQuantity(dto);
    }

}
