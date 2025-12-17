package com.facenet.wms.web.rest;

import com.facenet.wms.service.VendorService;
import com.facenet.wms.service.dto.VendorDTO;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/vendor")
public class VendorResource {
    @Autowired
    private VendorService vendorService;

    @GetMapping("/list")
    public ResponseEntity<?> getAllVendor() {
        return vendorService.getAllVendorCode();
    }

    @PostMapping("/search")
    public ResponseEntity<?> getVendorByItem(@RequestBody PageFilterInput2<VendorDTO> filterInput ){
        return vendorService.search(filterInput);
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody VendorDTO dto ){
        return vendorService.create(dto);
    }

    @PostMapping("/update")
    public ResponseEntity<?> update(@RequestBody VendorDTO dto ){
        return vendorService.update(dto);
    }

    @DeleteMapping("/delete/{vendorCode}")
    public ResponseEntity<?> create(@PathVariable String vendorCode ){
        return vendorService.delete(vendorCode);
    }

    @GetMapping("/export-vendor")
    public byte[] exportExcelImportExportReport() {
        return vendorService.exportExcelVendor();
    }
}
