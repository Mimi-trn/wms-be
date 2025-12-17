package com.facenet.wms.web.rest;

import com.facenet.wms.service.LocationItemService;
import com.facenet.wms.service.dto.MappedItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping(path = "/api/location-item")
public class LocationItemResource
{
    private final LocationItemService locationItemService;

    public LocationItemResource(LocationItemService locationItemService) {
        this.locationItemService = locationItemService;
    }

    @GetMapping("/map-item")
    public ResponseEntity<CommonResponse<?>> mapLocationWithItem (
        @RequestParam String locationCode,
        @RequestParam String itemCode
    )
    {
        locationItemService.mapLocationWithItem(locationCode, itemCode);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success().message("Map hàng hóa thành công"));
    }

    @PostMapping("/get-all/{locationCode}")
    public ResponseEntity<PageResponse<List<MappedItemDTO>>> getListMappedItem(@RequestBody PageFilterInput<MappedItemDTO> body, @PathVariable String locationCode) {
        Pageable pageable = body.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(body.getPageNumber(), body.getPageSize());
        PageResponse<List<MappedItemDTO>> result = locationItemService.getListMappedItem(body, pageable, locationCode);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/delete/{mappedItemId}")
    public ResponseEntity<CommonResponse<?>> deleteMappedItem(@PathVariable Integer mappedItemId)
    {
        locationItemService.deleteMappedItem(mappedItemId);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success().message("Hủy map hàng hóa thành công"));
    }

    @PostMapping("/import-excel/{locationCode}")
    public ResponseEntity<CommonResponse<?>> uploadExcelFile(@RequestParam("file") MultipartFile file, @PathVariable String locationCode) {
        return locationItemService.importExcelData(locationCode, file);
    }

    @GetMapping("/get-location-by-product/{productCode}")
    public CommonResponse<List<LocationItemService.LocationByProductCodeResponse>> getLocationByProductCode (@PathVariable String productCode)
    {
        return new CommonResponse<>().success().data(locationItemService.getLocationByProductCode(productCode));
    }

}
