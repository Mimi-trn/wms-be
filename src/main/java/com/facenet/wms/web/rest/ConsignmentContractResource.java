package com.facenet.wms.web.rest;

import com.facenet.wms.service.ConsignmentContractService;
import com.facenet.wms.service.MDMService;
import com.facenet.wms.service.dto.ConsignmentContractDTO;
import com.facenet.wms.service.dto.CustomerDTO;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/consignment-contract")
public class ConsignmentContractResource {

    @Autowired
    ConsignmentContractService consignmentContractService;

    @Autowired
    MDMService mdmService;

    @PreAuthorize("hasAnyAuthority('wms_consignment-contract_view', 'FCIM_ADMIN')")
    @PostMapping("/search")
    public CommonResponse getContractList(@RequestBody PageFilterInput<ConsignmentContractDTO> input) {
        return consignmentContractService.getAllContract(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_consignment-contract_create', 'FCIM_ADMIN')")
    @PostMapping("/new")
    public CommonResponse createContract(@RequestBody ConsignmentContractDTO consignmentContractDTO) throws JsonProcessingException {
        return consignmentContractService.createContract(consignmentContractDTO);
    }

    @PreAuthorize("hasAnyAuthority('wms_consignment-contract_update', 'FCIM_ADMIN')")
    @PutMapping("/{consignmentContractCode}")
    public CommonResponse updateContract(
        @RequestBody ConsignmentContractDTO consignmentContractDTO,
        @PathVariable String consignmentContractCode
    ) throws JsonProcessingException {
        return consignmentContractService.updateContract(consignmentContractDTO, consignmentContractCode);
    }

    @PreAuthorize("hasAnyAuthority('wms_consignment-contract_update', 'FCIM_ADMIN')")
    @DeleteMapping("/item-contract/{consignmentContractCode}")
    public CommonResponse removeItemFromContract(@PathVariable String consignmentContractCode, @RequestBody List<String> itemCode) {
        return consignmentContractService.removeItemFromContract(consignmentContractCode, itemCode);
    }

    @PreAuthorize("hasAnyAuthority('wms_consignment-contract_view', 'FCIM_ADMIN')")
    @PostMapping("/item-list")
    public CommonResponse getItemListOfContract(@RequestBody PageFilterInput<ItemDTO> input) {
        return consignmentContractService.getItemListOfContract(input);
    }

    @PreAuthorize("hasAnyAuthority('wms_consignment-contract_delete', 'FCIM_ADMIN')")
    @DeleteMapping("/{consignmentContractCode}")
    public CommonResponse deleteContract(@PathVariable String consignmentContractCode) {
        return consignmentContractService.deleteContract(consignmentContractCode);
    }

    @PreAuthorize("hasAnyAuthority('wms_consignment-contract_view', 'FCIM_ADMIN')")
    @PostMapping("/customer-list-from-mdm")
    public CommonResponse getCustomerList(@RequestBody PageFilterInput2<CustomerDTO> input) {
        PageResponse<List<CustomerDTO>> customer = mdmService.callApiMdmCustomer(input).getBody();
        return customer;
    }
}
