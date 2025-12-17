package com.facenet.wms.web.rest;

import com.facenet.wms.service.StorageRequestService;
import com.facenet.wms.service.dto.GrnMobileV1DTO;
import com.facenet.wms.service.dto.LocationPackageDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/storage-request")
public class StorageRequestResource {

    @Autowired
    StorageRequestService storageRequestService;

    @PostMapping("")
    public ResponseEntity<?> getStorageListMobileV1(@RequestBody PageFilterInput<GrnMobileV1DTO> input) {
        return storageRequestService.getGrnListMobileV1(input);
    }

    @GetMapping("/detail/{code}")
    public ResponseEntity<?> getStorageDetail(@PathVariable(name = "code") String code) {
        return storageRequestService.getStorageRequestDetail(code);
    }

    @GetMapping("/{storageRequestCode}/location-list")
    public CommonResponse getLocation(
        @PathVariable("storageRequestCode")String storageRequestCode,
        @RequestParam("pageSize")Integer pageSize,
        @RequestParam("pageIndex")Integer pageIndex) {
        return storageRequestService.findLocationtoStore(storageRequestCode,pageIndex,pageSize);
    }
    @GetMapping("/{storageRequestCode}/{locationCode}")
    public CommonResponse getPackage(
        @PathVariable("storageRequestCode")String storageRequestCode,
        @PathVariable("locationCode")String locationCode,
        @RequestParam("pageSize")Integer pageSize,
        @RequestParam("pageIndex")Integer pageIndex) {
        return storageRequestService.findPackageNeedToBeStored(storageRequestCode, locationCode, pageIndex, pageSize);
    }

    @PostMapping("/putaway")
    public ResponseEntity<?> putawayPackage(@RequestBody List<LocationPackageDTO> locationPackageDTOList) {
        return storageRequestService.putawayPackage(locationPackageDTOList);
    }
}
