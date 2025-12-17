package com.facenet.wms.service;
import com.facenet.wms.domain.VendorParamEntity;
import com.facenet.wms.repository.VendorParamRepository;
import com.facenet.wms.service.dto.VendorParamDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.mapper.VendorParamMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class VendorParamService {
    private final Logger log = LoggerFactory.getLogger(VendorParamService.class);

    @Autowired
    private VendorParamRepository vendorParamRepository;

    @Autowired
    private VendorParamMapper vendorParamMapper;

    public ResponseEntity<?> getVendorParamInfo(VendorParamDTO vendorParamDTO) {
        if(!vendorParamDTO.IsValid()) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>()
                    .result("400", "Invalid request, vendorCode and productCode must not be null", false));
        }
        VendorParamEntity vendorParam = vendorParamRepository
            .findByVendorCodeAndProductCodeAndIsActiveTrue(vendorParamDTO.getVendorCode(), vendorParamDTO.getProductCode());
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(vendorParamMapper.toDto(vendorParam)));
    }

    public ResponseEntity<?> createOrUpdateVendorParam(VendorParamDTO vendorParamDTO) {
        if(!vendorParamDTO.IsValid()) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>()
                    .result("400", "Invalid request, vendorCode and productCode must not be null", false));
        }
        VendorParamEntity vendorParam = vendorParamRepository
            .findByVendorCodeAndProductCodeAndIsActiveTrue(vendorParamDTO.getVendorCode(), vendorParamDTO.getProductCode());
        String message = "";
        if(vendorParam == null) {
            vendorParam = vendorParamMapper.toEntity(vendorParamDTO);
            message = "Create new vendorParam successfully";
        } else if(vendorParam.getParamValue() != vendorParamDTO.getParamValue() ||
        vendorParam.getExchangeRate() != vendorParamDTO.getExchangeRate()) {
            vendorParamMapper.updateFromDTO(vendorParam, vendorParamDTO);
            message = "Update vendorParam successfully";
        }
        vendorParamRepository.save(vendorParam);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success(message));
    }
}
