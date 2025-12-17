package com.facenet.wms.web.rest;

import com.facenet.wms.service.TransferRequestService;
import com.facenet.wms.service.dto.TransferRequestDTO;
import com.facenet.wms.service.dto.TransferRequestFilterDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.TransferRequestRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfer-request")
@RequiredArgsConstructor
public class TransferRequestResource {

    private final TransferRequestService transferRequestService;

    @PostMapping("/add")
    public ResponseEntity<?> create(@RequestBody TransferRequestRequest input) {
        return transferRequestService.create(input);
    }

    /**
     * Lấy danh sách yêu cấu chuyển kho
     */
    @PostMapping("/paged")
    public CommonResponse<Page<TransferRequestDTO>> getPagedTransferRequests(@RequestBody PageFilterInput<TransferRequestFilterDTO> input) {
        Page<TransferRequestDTO> result = transferRequestService.getAllTransferRequest(input);
        return new CommonResponse<>().success("Tìm kiếm thành công").data(result);
    }

    /**
     * Lấy chi tiết yêu cầu chuyển kho
     */
    @GetMapping("/detail")
    public ResponseEntity<CommonResponse> getTransferDetail(@RequestParam String transferRequestCode) {
        return transferRequestService.getTransferRequestDetail(transferRequestCode);
    }

    /**
     * Từ chối yêu cầu chuyển kho
     */
    @PutMapping("/reject")
    public CommonResponse<?> rejectTransferRequest(@RequestParam String transferRequestCode) {
        return transferRequestService.rejectTransferRequest(transferRequestCode);
    }
}
