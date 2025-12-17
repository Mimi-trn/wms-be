package com.facenet.wms.web.rest;

import com.facenet.wms.service.PackageService;
import com.facenet.wms.service.dto.LocationPackageDTO;
import com.facenet.wms.service.dto.PackageDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(path = "/api/package")
public class PackageResource {

    @Autowired
    private PackageService packageService;

    @PreAuthorize("hasAnyAuthority('wms_package_view', 'FCIM_ADMIN')")
    @PostMapping("")
    public ResponseEntity<?> getAll(@RequestBody PageFilterInput<PackageDTO> input) {
        return packageService.getAll(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_package_update', 'FCIM_ADMIN')")
    @PutMapping("")
    public ResponseEntity<?> updatePackage(@RequestBody PackageDTO input) {
        return packageService.updatePackage(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_package_delete', 'FCIM_ADMIN')")
    @DeleteMapping("")
    public ResponseEntity<?> deletePackage(@RequestParam (value = "id") Integer id) {
        return packageService.deletePackage(id);
    }

    @PreAuthorize("hasAnyAuthority('wms_package_create', 'FCIM_ADMIN')")
    @PostMapping("/new")
    public ResponseEntity<?> createPackage(@RequestBody PackageDTO packageDTO) {
        return packageService.createPackage(packageDTO);
    }

    @PreAuthorize("hasAnyAuthority('wms_package_view', 'FCIM_ADMIN')")
    @PostMapping("/location-package")
    public CommonResponse getLocationPackageList(@RequestBody PageFilterInput<LocationPackageDTO> input) {
        return packageService.getLocationPackageList(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_package_update', 'FCIM_ADMIN')")
    @PostMapping("/location-package-new")
    public ResponseEntity<?> assignLocationToPackage(@RequestBody List<LocationPackageDTO> input) {
        return packageService.assignLocationToPackage(input);
    }

    @GetMapping("/detail/storage-request/{id}")
    public ResponseEntity<?> getPackageByIdForStorageRequest(@PathVariable (value = "id") Integer id) {
        return packageService.getPackageByIdForStorageRequest(id);
    }
}
