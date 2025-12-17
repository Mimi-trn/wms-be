package com.facenet.wms.web.rest;

import com.facenet.wms.service.WarehouseService;
import com.facenet.wms.service.dto.WarehouseDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping(path = "/api/warehouses")
public class WarehouseResource {

    @Autowired
    private WarehouseService warehouseService;

    @GetMapping("")
    public ResponseEntity<?> getAllWarehouseAvailable() {
        return warehouseService.getAllWarehouseAvailable();
    }

    @PostMapping("")
    public ResponseEntity<?> getListWarehouse(@RequestBody PageFilterInput<WarehouseDTO> input) {
        return warehouseService.getListWarehouse(input);
    }

    @PostMapping("/new")
    public ResponseEntity<?> createWarehouse(@RequestBody WarehouseDTO newWarehouse) {
        return warehouseService.createWareHouse(newWarehouse);
    }

    @PutMapping("/{code}")
    public ResponseEntity<?> updateWarehouse(@RequestBody WarehouseDTO newWarehouse, @PathVariable String code) {
        return warehouseService.updateWarehouse(newWarehouse, code);
    }

    @PreAuthorize("hasAnyAuthority('wms_warehouse_delete', 'FCIM_ADMIN')")
    @DeleteMapping("/{code}")
    public ResponseEntity<?> deleteWarehouse(@PathVariable String code) {
        return warehouseService.deleteWarehouse(code);
    }

    @PostMapping("/{code}")
    public ResponseEntity<?> activeWarehouse(@PathVariable String code) {
        return warehouseService.activeWarehouse(code);
    }
}
