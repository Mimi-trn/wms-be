package com.facenet.wms.service;

import com.facenet.wms.domain.ExportRequestEntity;
import com.facenet.wms.domain.ItemExportEntity;
import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import com.facenet.wms.enums.NotificationEnum;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.ExportRequestCustomRepository;
import com.facenet.wms.repository.custom.ItemExportCustomRepository;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.ExportRequestV2;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ExportRequestMapper;
import com.facenet.wms.service.mapper.ItemExportMapper;
import com.facenet.wms.service.utils.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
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

@Service
@Transactional
public class ExportRequestService {

    private final Logger log = LoggerFactory.getLogger(ExportRequestService.class);

    @Autowired
    private ExportRequestCustomRepository exportRequestCustomRepository;

    @Autowired
    private ItemExportRepository itemExportRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private ExportRequestRepository exportRequestRepository;

    @Autowired
    private ExportRequestMapper exportRequestMapper;

    @Autowired
    private ItemExportCustomRepository itemExportCustomRepository;

    @Autowired
    private ItemExportMapper itemExportMapper;

    @Autowired
    private ItemExportService itemExportService;

    @Autowired
    private WoProductExportRepository woProductExportRepository;

    @Autowired
    private StockCustomRepositorty stockCustomRepositorty;

    @Autowired
    private ExportItemLocationPackageRepository exportItemLocationPackageRepository;

    @Autowired
    MailService mailService;

    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;

    @Autowired
    private WoMaterialExportService woMaterialExportService;

    @Autowired
    private APSService apsService;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private BusinessLogService businessLogService;

    /**
     * Lấy danh sách yêu cầu xuất kho
     * @param filterInput
     * @return danh sách yêu cầu xuất kho sau khi lọc và phân trang
     */
    public ResponseEntity<?> getAllExportRequest(PageFilterInput<ExportRequestDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<ExportRequestDTO> result = exportRequestCustomRepository.getAll(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<ExportRequestDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    /**
     * Xem chi tiết yêu cầu xuất kho
     * @param exportRequestCode Mã yêu cầu xuất kho
     * @return
     */
    public ResponseEntity<?> getExportRequestDetail(String exportRequestCode) {
        if (StringUtils.isEmpty(exportRequestCode)) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "export request code can not be empty", false));
        }
        ExportRequestDTO exportRequestDTO = exportRequestCustomRepository.getExportRequestDetail(exportRequestCode);
        if (exportRequestDTO == null) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("404", "This export request does not exists", false));
        }
        List<ItemExportDTO> listItem;
        //query lấy danh sách hàng hóa của phiếu dựa vào loại xuất kho
        if (exportRequestDTO.getExportType() == Constants.EXPORT_TYPE_MATERIAL) {
            listItem = itemExportCustomRepository.getAllItemMaterialByExportRequestCode(exportRequestCode);
        } else if (exportRequestDTO.getExportType() == Constants.EXPORT_TYPE_PRODUCT) {
            listItem = itemExportCustomRepository.getAllItemProductByExportRequestCode(exportRequestCode);
        } else {
            listItem = itemExportCustomRepository.getAllItemOtherByExportRequestCode(exportRequestCode);
        }
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(new ExportRequestV2(exportRequestDTO, listItem)));
    }

    /**
     * Gửi duyệt yêu cầu nhập kho
     * Thêm mới hoặc cập nhật yêu cầu nhập kho (nếu là bản nháp)
     * @param textInput
     * @return
     */
    //TODO DONE
    @Transactional
    public ResponseEntity<?> createOrUpdateExportRequest(ExportRequestV2 textInput) throws JsonProcessingException {
        if (!textInput.isValid()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Item list, export type, warehouse code cannot be empty"));
        }
        if (textInput.getExportRequestDTO().getExportType() == Constants.EXPORT_TYPE_MATERIAL) {
            if (StringUtils.isEmpty(textInput.getExportRequestDTO().getWoCode())) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Mã WO không được để trống", false));
            }
        }
        if (textInput.getListItem().size() == 0) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "Danh sách hàng hóa không được để trống", false));
        }
        // Kiểm tra số lượng yêu cầu có rỗng nếu không phải nhập kho thành phẩm
        for (ItemExportDTO itemExportDTO : textInput.getListItem()) {
            //Nếu không phải xuất thành phẩm:
            if (textInput.getExportRequestDTO().getExportType() != Constants.EXPORT_TYPE_PRODUCT) {
                // Kiểm tra đã nhập số lượng yêu cầu chưa
                if (itemExportDTO.getRequestQuantity() == null) {
                    return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(new CommonResponse<>().result("400", "Số lượng yêu cầu không được để trống", false));
                }
            }
        }
        ExportRequestEntity exportRequestEntity;
        String message;
        //create EmportRequest and Items
        if (StringUtils.isEmpty(textInput.getExportRequestDTO().getExportRequestCode())) {
            exportRequestEntity = exportRequestMapper.toEntity(textInput.getExportRequestDTO());
            exportRequestEntity.setExportRequestCode(
                "YCXK-FCIM-" +
                String.format(
                    "%07d",
                    (exportRequestRepository.count() > 0 ? exportRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                )
            );
            itemExportService.createListItemExportRequest(exportRequestEntity, textInput.getListItem());
            message = "Thêm mới yêu cầu xuất thành công";
            mailService.sendMailWhenHaveNewExportRequest(
                emailConfigurationRepository.findById(8).orElse(null),
                exportRequestEntity.getExportRequestCode(),
                mailService.link + "/export/list-request-export/" + exportRequestEntity.getExportRequestCode()
            );
            webSocketService.sendNotifyToGroupV2(NotificationEnum.WMS_EXPORT_REQUEST_CREATE, exportRequestEntity.getExportRequestCode());
        } else { //update ExportRequest
            if (
                exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(textInput.getExportRequestDTO().getExportRequestCode()) ==
                null
            ) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Import request not exist", false));
            }
            exportRequestEntity =
                exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(textInput.getExportRequestDTO().getExportRequestCode());
            exportRequestMapper.updateFromDTO(exportRequestEntity, textInput.getExportRequestDTO());
            itemExportService.updateListItemByExportRequest(exportRequestEntity.getExportRequestCode(), textInput.getListItem(), false);
            message = "Cập nhật yêu cầu xuất thành công";
        }
        exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_SEND_APPROVE);
        exportRequestRepository.save(exportRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(message));
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(ExportRequestEntity exportRequestEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : exportRequestEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(exportRequestEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(
                        new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(exportRequestEntity).toString())
                    );
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    //TODO DONE
    public ResponseEntity<?> createOrUpdateExportRequestDraft(ExportRequestV2 textInput) {
        String message;
        ExportRequestEntity exportRequestEntity;
        //create ImportRequest and Items
        if (StringUtils.isEmpty(textInput.getExportRequestDTO().getExportRequestCode())) {
            exportRequestEntity = exportRequestMapper.toEntity(textInput.getExportRequestDTO());
            exportRequestEntity.setExportRequestCode(
                "YCXK-FCIM-" +
                String.format(
                    "%07d",
                    (exportRequestRepository.count() > 0 ? exportRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                )
            );
            itemExportService.createListItemExportRequest(exportRequestEntity, textInput.getListItem());
            message = "Thêm mới yêu cầu xuất nháp thành công";
        } else {
            if (
                exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(textInput.getExportRequestDTO().getExportRequestCode()) ==
                null
            ) {
                return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("404", "Import request not exist", false));
            }
            exportRequestEntity =
                exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(textInput.getExportRequestDTO().getExportRequestCode());
            exportRequestMapper.updateFromDTO(exportRequestEntity, textInput.getExportRequestDTO());
            itemExportService.updateListItemByExportRequest(exportRequestEntity.getExportRequestCode(), textInput.getListItem(), true);
            message = "Cập nhật yêu cầu xuất nháp thành công";
        }
        exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_DRAFT);
        exportRequestRepository.save(exportRequestEntity);
        businessLogService.insertInsertionLog(Constants.FUNCTION.REQUEST_EXPORT_WAREHOUSE, toDetailLog(exportRequestEntity));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(message));
    }

    public ResponseEntity<?> createExportRequestAps(ExportRequestV2 textInput) {
        if (!textInput.isValid()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Item list, export type, warehouse code cannot be empty"));
        }
        if (!warehouseRepository.existsByWarehouseCode(textInput.getExportRequestDTO().getWarehouseCode())) {
            throw new CustomException("warehouse.notfound", textInput.getExportRequestDTO().getWarehouseCode());
        }
        if (textInput.getExportRequestDTO().getExportType() == Constants.EXPORT_TYPE_MATERIAL) {
            if (StringUtils.isEmpty(textInput.getExportRequestDTO().getWoCode())) {
                throw new CustomException("must.not.empty", "woCode");
            }
        }
        if (textInput.getListItem().size() == 0) {
            throw new CustomException("must.not.empty", "itemList");
        }
        // Kiểm tra số lượng yêu cầu có rỗng nếu không phải nhập kho thành phẩm
        if (textInput.getExportRequestDTO().getExportType() != Constants.EXPORT_TYPE_PRODUCT) {
            for (ItemExportDTO itemExportDTO : textInput.getListItem()) {
                if (itemExportDTO.getRequestQuantity() == null) {
                    throw new CustomException("must.not.empty", "requestQuantity");
                }
            }
        }
        ExportRequestEntity exportRequestEntity;
        //create EmportRequest and Items
        exportRequestEntity = exportRequestMapper.toEntity(textInput.getExportRequestDTO());
        exportRequestEntity.setExportRequestCode(
            "YCXK-FCIM-" +
            String.format("%07d", (exportRequestRepository.count() > 0 ? exportRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1)
        );
        itemExportService.createListItemExportRequest(exportRequestEntity, textInput.getListItem());
        exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_EXPORTING);
        exportRequestRepository.save(exportRequestEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Thêm mới yêu cầu xuất kho thành công"));
    }

    public ResponseEntity<?> getExportRequestByWoCode(String woCode) {
        if (StringUtils.isEmpty(woCode)) {
            throw new CustomException("must.not.empty", "WoCode");
        }
        ExportRequestEntity exportRequestEntity = exportRequestRepository.findByWoCodeAndIsActiveTrue(woCode);
        if (exportRequestEntity == null) {
            throw new CustomException("record.notfound");
        }
        ExportRequestDTO exportRequestDTO = exportRequestMapper.toDto(exportRequestEntity);
        List<ItemExportDTO> itemDTOList = itemExportMapper.toDto(
            itemExportRepository.findAllByExportRequestCodeAndIsActiveTrue(exportRequestEntity.getExportRequestCode())
        );
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(new ExportRequestV2(exportRequestDTO, itemDTOList)));
    }

    public void checkIfExportRequestCanClose(String exportRequestCode) {
        if (StringUtils.isEmpty(exportRequestCode)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "exportRequestCode");
        }
        ExportRequestEntity exportRequestEntity = exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(exportRequestCode);
        if (exportRequestEntity == null) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "record.notfound");
        }
        //Kiểm tra yêu cầu đóng được không: với mỗi hàng hóa trong danh sách, số lượng cần xuất phải < 0
        // Nếu tất cả < 0 => đóng
        if (exportRequestEntity.getExportType() == Constants.EXPORT_TYPE_MATERIAL) {
            // lấy danh sách hàng hóa của yêu cầu
            List<ItemExportEntity> itemExportEntityList = itemExportRepository.findAllByExportRequestCodeAndIsActiveTrue(exportRequestCode);
            Boolean canClose = true;
            // Với mỗi hàng hóa, kiểm tra số lượng cần xuất > 0 hay không
            for (ItemExportEntity itemExportEntity : itemExportEntityList) {
                if (itemExportEntity.getUnexportedQuantity() > 0) { //Nếu > 0 -> không thể đóng
                    canClose = false;
                    break;
                }
            }
            if (canClose) { //Nếu tất cả số lượng cần xuất <= 0 -> đóng yêu cầu xuất kho
                exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_DONE);
            }
        } else {
            //Nếu không phải xuất thành phẩm, sau khi tạo phiếu, cập nhật trạng thái yêu cầu thành hoàn thành
            exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_DONE);
        }
        exportRequestRepository.save(exportRequestEntity);
    }
}
