package com.facenet.wms.service;

import com.facenet.wms.domain.WoProductExportEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.repository.custom.WoProductExportCustomRepository;
import com.facenet.wms.service.dto.WoProductExportDTO;
import com.facenet.wms.service.dto.WorkOrderDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.WoProductExportMapper;
import com.facenet.wms.service.utils.Message;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WoProductExportService {

    private final Logger log = LoggerFactory.getLogger(WoProductExportService.class);

    @Autowired
    private WoProductExportRepository woProductExportRepository;

    @Autowired
    private WoProductExportMapper woProductExportMapper;

    @Autowired
    private WoProductExportCustomRepository woProductExportCustomRepository;

    @Autowired
    private StockCustomRepositorty stockCustomRepositorty;

    public ResponseEntity<?> createProductList(List<WoProductExportDTO> productExportDTOList) {
        if (productExportDTOList.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "Item List");
        }
        for (WoProductExportDTO productExportDTO : productExportDTOList) {
            if (StringUtils.isEmpty(productExportDTO.getProductCode())) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "Product code");
            }
            if (StringUtils.isEmpty(productExportDTO.getWoCode())) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "Wo code");
            }
            productExportDTO.setIsExport(false);
            productExportDTO.setImportQuantity(0D);
            productExportDTO.setExportQuantity(0D);
        }
        woProductExportRepository.saveAll(woProductExportMapper.toEntity(productExportDTOList));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Thêm mới hàng hóa xuất thành công"));
    }

    public ResponseEntity<?> getListProductExport(PageFilterInput<WorkOrderDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<WorkOrderDTO> result = woProductExportCustomRepository.getAllProduct(filterInput, pageable);

        return ResponseEntity.status(HttpStatus.OK).body(new PageResponse<List<WorkOrderDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    /**
     * Cập nhật số lượng hoàn thành
     * Sau khi aps hoàn thành 1 công đoạn sản xuất, cập nhật số lượng của wo tương ứng
     * @param productExportDTOList
     * @return
     */
    public ResponseEntity<?> updateCompleteQuantity(List<WoProductExportDTO> productExportDTOList) {
        if (productExportDTOList.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "productExportList");
        }
        WoProductExportEntity woProductExportEntity;
        for (WoProductExportDTO woProductExportDTO:productExportDTOList) {
            if (StringUtils.isEmpty(woProductExportDTO.getWoCode())
                || StringUtils.isEmpty(woProductExportDTO.getProductCode())
                || woProductExportDTO.getCompletedQuantity() == null) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "param.is.empty");
            }
            woProductExportEntity = woProductExportRepository.findByWoCodeAndProductCodeAndIsActiveTrue(woProductExportDTO.getWoCode(), woProductExportDTO.getProductCode());
            if (woProductExportEntity == null) {
                log.error("woCode: " + woProductExportDTO.getWoCode() + " - productCode: " + woProductExportDTO.getProductCode() + " không tồn tại");
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", Message.WO.PRODUCT_NOT_EXIST, false));
            } else {
                woProductExportEntity.setCompletedQuantity(woProductExportEntity.getCompletedQuantity() + woProductExportDTO.getCompletedQuantity());
            }
        }
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.WO.PRODUCT_COMPLETE_QUANTITY_UPDATE));
    }

}
