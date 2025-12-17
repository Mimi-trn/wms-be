package com.facenet.wms.web.rest;

import com.facenet.wms.service.EmployeeService;
import com.facenet.wms.service.MDMService;
import com.facenet.wms.service.dto.EmployeeDTO;
import com.facenet.wms.service.dto.EmployeeDTOV2;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class EmployeeResource {
    @Autowired
    EmployeeService employeeService;
    @Autowired
    MDMService mdmService;

    @PostMapping("")
    public CommonResponse search(@RequestBody PageFilterInput<EmployeeDTO> input) {
        return employeeService.getAll(input);
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody EmployeeDTO input) {
        return employeeService.create(input);
    }

    @PostMapping("/update")
    public ResponseEntity<?> update(@RequestBody EmployeeDTO input) {
        return employeeService.update(input);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> create(@RequestParam String employeeCode) {
        return employeeService.delete(employeeCode);
    }

    @PostMapping("/mdm")
    public CommonResponse search2(@RequestBody PageFilterInput2<EmployeeDTOV2> input) {
        PageResponse response = mdmService.callApiEmployee(input).getBody();
        return new PageResponse().dataCount(response.getDataCount()).data(response.getData()).success();
    }

    @PostMapping("/v2")
    public CommonResponse search(@RequestBody PageFilterInput2<EmployeeDTO> input) {
        return employeeService.getAllV2(input);
    }

    @GetMapping("/export-employee")
    public byte[] exportExcelEmployee() {
        return employeeService.exportExcelEmployee();
    }
}
