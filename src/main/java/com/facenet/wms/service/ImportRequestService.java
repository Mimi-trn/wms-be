package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.ImportRequestCustomRepository;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.WmsImportRequestDTO;
import com.facenet.wms.service.dto.request.IqcRequest;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ImportRequestEntityMapper;
import com.facenet.wms.service.mapper.ItemMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import io.undertow.server.handlers.form.MultiPartParserDefinition;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


@Service
@Transactional
@AllArgsConstructor
public class ImportRequestService {

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private ImportRequestEntityMapper importRequestEntityMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private ImportRequestCustomRepository importRequestCustomRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private QMSService qmsService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private FileDataService fileDataService;

    @Autowired
    private FileDataRepository fileDataRepository;

    @Autowired
    private ReasonRepository reasonRepository;

    @Autowired
    private BusinessLogService businessLogService;

    private List<WmsBusinessDetailLogEntity> toDetailLog(ImportRequestEntity importRequestEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : importRequestEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(importRequestEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(
                        new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(importRequestEntity).toString())
                    );
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public ResponseEntity<?> getListImportRequest(PageFilterInput<WmsImportRequestDTO> input, Boolean isProcess, Integer type) {
        Integer qcItem = 0;
        Integer totalItem = 0;
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());
        Page<WmsImportRequestDTO> listImportRequest = importRequestCustomRepository.getAll(input, pageable, isProcess, type);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                new PageResponse<List<WmsImportRequestDTO>>(listImportRequest.getTotalElements())
                    .success()
                    .data(listImportRequest.getContent())
            );
    }

    public ResponseEntity<?> getImportRequestDetail(String code, Boolean qcPassed) {
        WmsImportRequestDTO importRequestDTO = importRequestCustomRepository.getImportRequestDetail(code);
        List<ItemDTO> itemDTOList;
        if (qcPassed) {
            itemDTOList = itemMapper.toDto(itemRepository.findAllByImportRequestCodeAndGrnCodeNullAndStatusAndIsActiveTrue(code, 2));
        } else {
            itemDTOList = itemMapper.toDto(itemRepository.findAllByImportRequestCodeAndGrnCodeNullAndIsActiveTrue(code));
        }
        if (code == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Invalid input data"));
        }
        if (importRequestDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse<>().isOk(false).message("Import request not exist"));
        }
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get import request successfully").data(new IqcRequest(importRequestDTO, itemDTOList)));
    }

    public ResponseEntity<?> changeStatus(String code, Integer status) {
        List<ImportRequestEntity> listImportRequest = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(code);
        if (listImportRequest.size() == 0) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "importrequest.notfound");
        }
        ImportRequestEntity importRequestOld = listImportRequest.get(0);
        ImportRequestEntity importRequestNew = listImportRequest.get(0);
        importRequestRepository
            .findById(listImportRequest.get(0).getId())
            .ifPresent(importRequest -> {
                importRequest.setStatus(status);
            });
        importRequestNew.setStatus(status);
        businessLogService.insertUpdateLog(
            Constants.FUNCTION.HANDLE_IQC_FAILD,
            businessLogService.toUpdateLogDetail(importRequestOld, importRequestNew)
        );
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Change import request status successfully"));
    }

    public ResponseEntity<?> changeToIqc(String importRequestCode, List<ItemDTO> itemList) {
        ItemEntity itemEntity;
        List<String> productCodeList = new ArrayList<>();
        ImportRequestEntity importRequest = importRequestRepository.findByImportRequestCodeAndIsActiveTrue(importRequestCode).get(0);
        if (importRequest == null) {
            throw new CustomException(HttpStatus.NOT_FOUND, "not.found", "import request");
        }
        if (!itemRepository.isItemExistsByStatus(importRequestCode, Constants.ITEM.STATUS_QC_FAIL)) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Không có hàng hóa qc-failed", false));
        }
        if (itemList.isEmpty()) {
            List<ItemEntity> itemEntityList = itemRepository.findAllByImportRequestCodeAndStatusAndIsActiveTrue(importRequestCode, 3);
            for (ItemEntity item : itemEntityList) {
                item.setStatus(1);
                item.setNumberOfQc((item.getNumberOfQc() > 0 ? item.getNumberOfQc() : 0) + 1);
                productCodeList.add(item.getProductCode());
                itemRepository.save(item);
            }
        } else {
            for (ItemDTO itemDTO : itemList) {
                itemEntity = itemRepository.findByIdAndIsActiveTrue(itemDTO.getId());
                if (itemEntity.getStatus() != 3) {
                    throw new CustomException(HttpStatus.BAD_REQUEST, "item.notQcFailed", itemEntity.getProductCode());
                }
                itemEntity.setStatus(1);
                itemEntity.setNumberOfQc((itemEntity.getNumberOfQc() > 0 ? itemEntity.getNumberOfQc() : 0) + 1);
                productCodeList.add(itemEntity.getProductCode());
                itemRepository.save(itemEntity);
            }
        }
        importRequest.setStatus(Constants.IQC.STATUS_SENT);
        importRequest.setIqcStatus(1);
        qmsService.callApiQmsIqcRequestAgain(importRequestCode);
        importRequestRepository.save(importRequest);
        businessLogService.insertInsertionLog(Constants.FUNCTION.IQC_FAIL, toDetailLog(importRequest));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Yêu cầu IQC lại thành công"));
    }

    public ResponseEntity<?> updateRequestAfterRefuse(
        Integer importRequestId,
        List<ItemDTO> itemDTOList,
        List<MultipartFile> fileData,
        List<MultipartFile> reportData
    ) throws IOException {
        //TODO check id, itemDTOList null
        if (importRequestId == null) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "import request id không được để trống", false));
        }

        if (itemDTOList.isEmpty()) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "danh sách hàng hóa không được để trống", false));
        }
        //TODO tìm ycnk theo id
        ImportRequestEntity importRequestEntity = importRequestRepository.findByIdAndIsActiveTrue(importRequestId);
        // Cập nhật số lượng yêu cầu, số lượng mở
        itemService.updateListItemByImportRequestCodeAfterRefuse(itemDTOList, false);
        // Nếu có file, cập nhật file mới và xóa các file cũ
        if (fileData != null) {
            try {
                fileDataService.deleteMultipleFileImportRequestCode(importRequestEntity.getImportRequestCode(), Constants.FILE_TYPE_OTHER);
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), fileData, Constants.FILE_TYPE_OTHER);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        if (reportData != null) {
            try {
                fileDataService.deleteMultipleFileImportRequestCode(importRequestEntity.getImportRequestCode(), Constants.FILE_TYPE_REPORT);
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), reportData, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        //TODO xóa mềm lý do từ chối, đổi trạng thái thành gửi duyệt
        List<ReasonEntity> reasonEntityList = reasonRepository.findByImportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(
            importRequestEntity.getImportRequestCode(),
            Constants.REASON.TYPE_REFUSE
        );
        reasonEntityList.forEach(reasonEntity -> reasonEntity.setIsActive(false));
        reasonRepository.saveAll(reasonEntityList);
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.RESEND_SUCCESS));
    }

    public ResponseEntity<?> updateRequestAfterRefuseV2(
        Integer importRequestId,
        WmsImportRequestDTO importRequestDTO,
        List<ItemDTO> itemDTOList,
        List<MultipartFile> fileData,
        List<MultipartFile> reportData
    ) throws IOException {
        //TODO check id, itemDTOList null
        if (importRequestId == null) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "import request id không được để trống", false));
        }

        if (itemDTOList.isEmpty()) {
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(new CommonResponse<>().result("400", "danh sách hàng hóa không được để trống", false));
        }
        //TODO tìm ycnk theo id
        ImportRequestEntity importRequestEntity = importRequestRepository.findByIdAndIsActiveTrue(importRequestId);
        importRequestEntityMapper.updateFromDTO(importRequestEntity, importRequestDTO);
        // Cập nhật số lượng yêu cầu, số lượng mở
        itemService.updateListItemByImportRequestCodeAfterRefuse(itemDTOList, false);
        // Nếu có file, cập nhật file mới và xóa các file cũ
        if (fileData != null) {
            try {
                fileDataService.deleteMultipleFileImportRequestCode(importRequestEntity.getImportRequestCode(), Constants.FILE_TYPE_OTHER);
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), fileData, Constants.FILE_TYPE_OTHER);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        if (reportData != null) {
            try {
                fileDataService.deleteMultipleFileImportRequestCode(importRequestEntity.getImportRequestCode(), Constants.FILE_TYPE_REPORT);
                fileDataService.uploadMultipleFile(importRequestEntity.getImportRequestCode(), reportData, Constants.FILE_TYPE_REPORT);
            } catch (MultiPartParserDefinition.FileTooLargeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
            }
        }
        //TODO xóa mềm lý do từ chối, đổi trạng thái thành gửi duyệt
        List<ReasonEntity> reasonEntityList = reasonRepository.findByImportRequestCodeAndTypeAndIsActiveIsTrueOrderByIdDesc(
            importRequestEntity.getImportRequestCode(),
            Constants.REASON.TYPE_REFUSE
        );
        reasonEntityList.forEach(reasonEntity -> reasonEntity.setIsActive(false));
        reasonRepository.saveAll(reasonEntityList);
        importRequestEntity.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.IMPORT_REQUEST.RESEND_SUCCESS));
    }

    public Double getTotalRequestQuantityBySellOrderProducts(List<String> sellOrderProducts) {
        return importRequestRepository.findTotalRequestQuantityBySellOrderProducts(sellOrderProducts);
    }

    @Transactional
    public ResponseEntity<?> approve(String importRequestCode, List<ItemDTO> dtos) {
        for(ItemDTO dto : dtos) {
            ItemEntity item = itemRepository.findAllByImportRequestCodeAndProductCodeAndGrnCodeNullAndIsActiveTrue(importRequestCode, dto.getProductCode());
            if (Objects.equals(dto.getConclusion(), "PASS")) {
                item.setConclusion(dto.getConclusion());
                item.setStatus(2);
            }
            else if (Objects.equals(dto.getConclusion(), "FAILED")) {
                item.setConclusion(dto.getConclusion());
                item.setStatus(3);
            }

            itemRepository.save(item);
        }

        List<ItemEntity> itemEntityList = itemRepository.findAllByImportRequestCodeAndConclusionIsNull(importRequestCode);
        if (itemEntityList.isEmpty()) {
            Optional<ImportRequestEntity> importRequestOpt = importRequestRepository.findByImportRequestCode(importRequestCode);
            if (importRequestOpt.isPresent()) {
                ImportRequestEntity importRequest = importRequestOpt.get();
                importRequest.setStatus(Constants.IMPORT_REQUEST.STATUS_NEW);
                importRequestRepository.save(importRequest);
            }
        }

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }
}
