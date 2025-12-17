package com.facenet.wms.service;

import com.facenet.wms.domain.ItemExportEntity;
import com.facenet.wms.domain.WoMaterialExportEntity;
import com.facenet.wms.repository.ItemExportRepository;
import com.facenet.wms.repository.WoMaterialExportRepository;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.repository.custom.WoMaterialExportCustomRepository;
import com.facenet.wms.service.dto.WoMaterialExportDTO;
import com.facenet.wms.service.dto.WorkOrderItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.WoMaterialExportMapper;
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
import java.util.Objects;

@Service
@Transactional
public class WoMaterialExportService {

    private final Logger log = LoggerFactory.getLogger(WoMaterialExportService.class);

    @Autowired
    private WoMaterialExportRepository woMaterialExportRepository;

    @Autowired
    private WoMaterialExportMapper woMaterialExportMapper;

    @Autowired
    private WoMaterialExportCustomRepository woMaterialExportCustomRepository;

    @Autowired
    private StockCustomRepositorty stockCustomRepositorty;

    @Autowired
    private APSService apsService;

    @Autowired
    private ItemExportRepository itemExportRepository;

    public void createMaterialList(List<WoMaterialExportDTO> materialExportDTOList) {
        log.info("Start createMaterialList");
        if (materialExportDTOList.isEmpty()) {
            log.info("Danh sách nguyên vật liệu trống");
            return;
        }
        for (WoMaterialExportDTO materialExportDTO : materialExportDTOList) {
            if (StringUtils.isEmpty(materialExportDTO.getProductCode())) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "Product code");
            }
            if (StringUtils.isEmpty(materialExportDTO.getWoCode())) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "Wo code");
            }
            materialExportDTO.setImportQuantity(0D);
            materialExportDTO.setExportQuantity(0D);
        }
        woMaterialExportRepository.saveAll(woMaterialExportMapper.toEntity(materialExportDTOList));
    }

    public ResponseEntity<?> getListBomMaterialExport(PageFilterInput<WorkOrderItemDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<WorkOrderItemDTO> result = woMaterialExportCustomRepository.getAllMaterial(filterInput, pageable);
        List<WorkOrderItemDTO> workOrderItemDTOList = result.getContent();
        for (WorkOrderItemDTO workOrderItemDTO : workOrderItemDTOList) {
            List<ItemExportEntity> itemExportEntityList = itemExportRepository
                .findAllByItemCodeAndWoCodeAndGdnCodeNull(
                    workOrderItemDTO.getItemCode(),
                    workOrderItemDTO.getWoCode()
                );

            double totalIssued = itemExportEntityList.stream()
                .map(ItemExportEntity::getIssuedQuantity)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();

            workOrderItemDTO.setIssuedQuantity(totalIssued);

        }


        return ResponseEntity.status(HttpStatus.OK).body(new PageResponse<List<WorkOrderItemDTO>>(result.getTotalElements()).success().data(workOrderItemDTOList));
    }

    /**
     * Kiểm tra nvl của WO đã xuất hết chưa
     * Nếu đã xuất hết -> cập nhật trạng thái wo
     * @param woCode
     */
    public void checkIfWorkOrderMaterialFinishExport(String woCode) {
        Boolean canClose = true;
        List<WoMaterialExportEntity> materialExportEntityList = woMaterialExportRepository.findAllByWoCodeAndIsActiveIsTrue(woCode);
        for (WoMaterialExportEntity materialExportEntity:materialExportEntityList) {
            if (materialExportEntity.getUnexportedQuantity() > 0) {
                canClose = false;
                break;
            }
        }
        // Chỉ gọi service cập nhật WO bên APS khi có thông tin mã WO hợp lệ
        if(!StringUtils.isEmpty(woCode) && canClose){
        {
            try {
                apsService.callApiApsUpdateWorkOrderExportStatus(woCode, true);
            } catch (Exception e) {
                throw e;
            }
        }

//            WmsWoEntity woEntity = wmsWoRepository.findByWoCode(woCode);
//            if (woEntity == null) {
//                woEntity = new WmsWoEntity(woCode, true);
//            } else {
//                woEntity.setIsExportMaterialFinish(true);
//            }
//            wmsWoRepository.save(woEntity);
        }
    }
}
