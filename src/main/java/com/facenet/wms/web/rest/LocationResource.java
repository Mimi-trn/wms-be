package com.facenet.wms.web.rest;

import com.facenet.wms.service.LocationService;
import com.facenet.wms.service.dto.LocationDTO;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.WarehouseDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.utils.Utils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/locations")
public class LocationResource {

    @Autowired
    LocationService locationService;

    @PostMapping("/new")
    public CommonResponse createLocation(@RequestBody LocationDTO locationDTO) {
        return locationService.createLocation(locationDTO);
    }

    @PreAuthorize("hasAnyAuthority('wms_location_view', 'FCIM_ADMIN')")
    @PostMapping("/location-list")
    public CommonResponse getLocation(@RequestBody PageFilterInput<LocationDTO> input) {
        return locationService.getLocation(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_location_view', 'FCIM_ADMIN')")
    @PostMapping("/location-list-v2")
    public ResponseEntity<CommonResponse> getLocationlist(@RequestBody PageFilterInput<WarehouseDTO> input) {
        return locationService.getLocationList(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_location_view', 'FCIM_ADMIN')")
    @PostMapping("/stock")
    public CommonResponse getStock(@RequestBody PageFilterInput<StockDTO> input) {
        return locationService.getStock(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_location_view', 'FCIM_ADMIN')")
    @PostMapping("/smallest")
    public ResponseEntity<?> getSmallestLocation(@RequestBody PageFilterInput<LocationDTO> input) {
        return locationService.getSmallestLocationList(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_location_update', 'FCIM_ADMIN')")
    @PutMapping("")
    public CommonResponse updateLocation(@RequestBody LocationDTO locationDTO) {
        return locationService.updateLocation(locationDTO);
    }

    @PreAuthorize("hasAnyAuthority('wms_location_delete', 'FCIM_ADMIN')")
    @DeleteMapping("/{locationId}")
    public CommonResponse deleteLocation(@PathVariable Integer locationId) {
        return locationService.deleteLocation(locationId);
    }

    @PreAuthorize("hasAnyAuthority('wms_location_view', 'FCIM_ADMIN')")
    @PostMapping("/smallest-location")
    public CommonResponse getSmallestLocationList(@RequestBody PageFilterInput<Integer> input) {
        List<LocationDTO> smallestLocationList = new ArrayList<>();
        PageResponse result = locationService.getSmallestLocation(input.getFilter(), smallestLocationList);
        if (input.getPageSize() > 0) {
            List<LocationDTO> dtoList = (List<LocationDTO>) result.getData();
            dtoList.sort(Comparator.comparing(LocationDTO::getId));
            result.setData(Utils.paginate(dtoList, input.getPageIndex(), input.getPageSize()));
        }
        return result;
    }

    @GetMapping("/by-product")
    public ResponseEntity<?> getLocationHaveProduct(
        @RequestParam(value = "productCode") String productCode,
        @RequestParam(value = "locationId") Integer locationWarehouseId
    ) {
        return locationService.getLocationHaveProduct(productCode, locationWarehouseId);
    }

    @DeleteMapping("/delete")
    public CommonResponse<?> deleteLocationByCode(@RequestParam String locationCode) {
        return locationService.deleteLocationByLocationCode(locationCode);
    }
}
