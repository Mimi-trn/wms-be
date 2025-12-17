package com.facenet.wms.web.rest;

import com.facenet.wms.domain.WmsBusinessLogEntity;
import com.facenet.wms.service.BusinessLogService;
import com.facenet.wms.service.dto.BusinessLogDTO;
import com.facenet.wms.service.dto.BusinessLogDetailDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageFilterInputV2;
import com.facenet.wms.service.dto.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/change-log")
public class WmsBusinessLogResource {

    private final BusinessLogService businessLogService;

    public WmsBusinessLogResource(BusinessLogService businessLogService) {
        this.businessLogService = businessLogService;
    }

    @PostMapping("")
    public PageResponse<List<WmsBusinessLogEntity>> getAllChangeLog(@RequestBody PageFilterInputV2<BusinessLogDTO> filter) {
        Page<WmsBusinessLogEntity> result = businessLogService.getAllChangeLog(filter);
        return new PageResponse<List<WmsBusinessLogEntity>>().success().data(result.getContent()).dataCount(result.getTotalElements());
    }

    @PostMapping("/{id}")
    public PageResponse<List<BusinessLogDetailDTO>> getAllChangeLogDetail(
        @RequestBody PageFilterInputV2<BusinessLogDetailDTO> filter,
        @PathVariable Long id
    ) {
        Page<BusinessLogDetailDTO> result = businessLogService.getChangeLogDetail(id, filter);
        return new PageResponse<List<BusinessLogDetailDTO>>().success().data(result.getContent()).dataCount(result.getTotalElements());
    }

    @PostMapping("/common-autocomplete")
    public CommonResponse getAutocomplete(@RequestBody PageFilterInputV2<BusinessLogDTO> input) {
        return new CommonResponse().success().data(businessLogService.getCommonAutocomplete(input));
    }
}

