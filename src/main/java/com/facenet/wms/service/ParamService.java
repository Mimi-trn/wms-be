package com.facenet.wms.service;

import com.facenet.wms.domain.ParamEntity;
import com.facenet.wms.repository.ParamRepository;
import com.facenet.wms.service.dto.ParamDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.mapper.ParamMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParamService {

    @Autowired
    private ParamRepository paramRepository;

    @Autowired
    private ParamMapper paramMapper;

    public ResponseEntity<?> getListParamByCode(String paramCode) {
        if (paramCode == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Missing input data"));
        }
        List<ParamDTO> listParam = paramMapper.toDto(paramRepository.findByParamCode(paramCode));
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get list param successfully").data(listParam));
    }

    public ResponseEntity<?> createOrUpdateParam(ParamDTO input) {
        if (!input.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
              .body(new CommonResponse<>().isOk(false).message("Missing input data"));
        }
        String message;
        ParamEntity param;
        List<ParamEntity> paramEntityList = paramRepository.findByParamValueIgnoreCase(input.getParamValue());
        if (paramEntityList.size() > 0) {
            param = paramEntityList.get(0);
            param.setExchangeRate(input.getExchangeRate());
            message = "Update param successfully";
        } else {
            param = paramMapper.toEntity(input);
            message = "Create new param successfully";
        }
        paramRepository.save(param);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(message));
    }

    public void updateParam(Integer id, Double exchangeRate) {
        ParamEntity paramEntity = paramRepository.findByParamId(id);
        if (paramEntity != null) {
            if (exchangeRate != paramEntity.getExchangeRate()) {
                paramEntity.setExchangeRate(exchangeRate);
                paramRepository.save(paramEntity);
            }
        }
    }
}
