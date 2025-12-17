package com.facenet.wms.web.rest;

import com.facenet.wms.service.PickupRequestService;
import com.facenet.wms.service.StorageRequestService;
import com.facenet.wms.service.dto.ExportItemLocationPackageDTO;
import com.facenet.wms.service.dto.GdnMobileV1DTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(path = "/api/pickup-request")
public class PickupRequestResource {

    @Autowired
    StorageRequestService storageRequestService;
    @Autowired
    PickupRequestService pickupRequestService;

    @GetMapping("/{gdnCode}/location-list")
    public CommonResponse getLocationtoPickup(
        @PathVariable("gdnCode")String gdnCode,
        @RequestParam("pageSize")Integer pageSize,
        @RequestParam("pageIndex")Integer pageIndex) {
        return pickupRequestService.findLocationToPickup(gdnCode, pageIndex,pageSize);
    }
    @GetMapping("/{gdnCode}/{locationCode}")
    public CommonResponse getPackage(
        @PathVariable("gdnCode")String gdnCode,
        @PathVariable("locationCode")String locationCode,
        @RequestParam("pageSize")Integer pageSize,
        @RequestParam("pageIndex")Integer pageIndex) {
        return pickupRequestService.findPackageNeedToPickup(gdnCode, locationCode, pageIndex, pageSize);
    }
    @PostMapping("")
    public CommonResponse getPickupListMobileV1(@RequestBody PageFilterInput<GdnMobileV1DTO> input) {
        return pickupRequestService.getGdnListMobileV1(input);
    }
    @GetMapping("/detail/{code}")
    public CommonResponse getStorageDetail(
        @PathVariable(name = "code") String code,
        @RequestParam("pageSize")Integer pageSize,
        @RequestParam("pageIndex")Integer pageIndex) {
        return pickupRequestService.getPickupRequestDetail(code, pageIndex, pageSize);
    }
    @PostMapping("/pickup")
    public CommonResponse pickupPackage(@RequestBody List<ExportItemLocationPackageDTO> dtoList) {
        return pickupRequestService.pickupPackage(dtoList);
    }
}
