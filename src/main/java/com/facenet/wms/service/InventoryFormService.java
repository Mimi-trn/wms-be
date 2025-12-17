package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.EmployeeCustomRepository;
import com.facenet.wms.repository.custom.InventoryFormCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.EmployeeMapper;
import com.facenet.wms.service.mapper.InventoryFormMapper;
import com.facenet.wms.service.mapper.ItemMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.ExcelHandle;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.reflect.Field;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class InventoryFormService {
    private static final Logger logger = LoggerFactory.getLogger(InventoryFormService.class);

    @Autowired
    InventoryFormRepository inventoryFormRepository;
    @Autowired
    InventoryRequestRepository inventoryRequestRepository;
    @Autowired
    InventoryFormMapper inventoryFormMapper;
    @Autowired
    DateTimeService dateTimeService;
    @Autowired
    InventoryFormCustomRepository inventoryFormCustomRepository;
    @Autowired
    ItemService itemService;
    @Autowired
    InventoryFormItemRepository inventoryFormItemRepository;
    @Autowired
    EmployeeCustomRepository employeeCustomRepository;
    @Autowired
    InventoryFormEmployeeRepository inventoryFormEmployeeRepository;
    @Autowired
    EmployeeRepository employeeRepository;
    @Autowired
    EmployeeMapper employeeMapper;
    @Autowired
    ItemMapper itemMapper;
    @Autowired
    GrnRepository grnRepository;
    @Autowired
    GdnRepository gdnRepository;
    @Autowired
    ExcelHandle excelHandle;
    @Autowired
    MDMService mdmService;
    @Autowired
    BusinessLogService businessLogService;
    @Autowired
    private EmployeeService employeeService;

    //TODO DONE
    public CommonResponse createInventoryForm(InventoryFormDTO inventoryFormDTO) {

        InventoryFormEntity inventoryFormEntity = new InventoryFormEntity();
        String newInventoryFormCode = "PKK-" + UUID.randomUUID().toString().substring(0,6);
        inventoryFormEntity.setInventoryFormCode(newInventoryFormCode);
        inventoryFormEntity.setIsProcessed(false); // "Đã xử lý" mặc định là true
        inventoryFormEntity.setWarehouseId(inventoryFormDTO.getWarehouseId());
        inventoryFormEntity.setStatus(2);
        inventoryFormEntity.setInventoryType(inventoryFormDTO.getInventoryType());
        inventoryFormEntity.setIsActive(true);
        inventoryFormRepository.save(inventoryFormEntity);

        inventoryFormRepository.save(inventoryFormEntity);
        for (InventoryFormItemDTO i : inventoryFormDTO.getItemList()) {

            if (i.getAuditQuantity() == null ) {
                return new CommonResponse().errorCode("400").message("Số lượng thực tế không được để trống!");
            }
            InventoryFormItemEntity item = new InventoryFormItemEntity();
            item.setInventoryFormCode(newInventoryFormCode);
            item.setAuditQuantity(i.getAuditQuantity());
            item.setRemainQuantity(i.getTotalStockQuantity());
            item.setDifferenceQuantity(Math.abs(i.getAuditQuantity() - i.getTotalStockQuantity()));
            item.setItemName(i.getItemName());
            item.setProductCode(i.getProductCode());
            item.setUom(i.getUom());
            inventoryFormItemRepository.save(item);
        }

        // TODO: validate người tham gia
        if (inventoryFormDTO.getParticipants().isEmpty()) {
            return new CommonResponse<>().errorCode("400").message("Chưa có nhân viên tham gia kiểm kê").isOk(false);
        }
        // gán người tham gia kiêm kê
        for (EmployeeDTOV2 i : inventoryFormDTO.getParticipants()) {
            InventoryFormEmployeeEntity inventoryFormEmployeeEntity = new InventoryFormEmployeeEntity();
            inventoryFormEmployeeEntity.setInventoryFormId(inventoryFormEntity.getId());
            inventoryFormEmployeeEntity.setEmployeeId(i.getId());
            inventoryFormEmployeeRepository.save(inventoryFormEmployeeEntity);
        }

        return new CommonResponse().success();
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(InventoryFormEntity inventoryFormEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : inventoryFormEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(inventoryFormEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(inventoryFormEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public CommonResponse getAll(PageFilterInput<InventoryFormDTO> input) {
        //updateInventoryStatus();
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<InventoryFormDTO> inventoryFormDTOS = inventoryFormCustomRepository.getAll(input, pageable);
        // duyệt ds id của nhân viên rồi call api mdm để điền thông tin
        inventoryFormDTOS.getContent().forEach(
            inventoryFormDTO -> {
                List<Integer> employeeIdList = inventoryFormEmployeeRepository.getByInventoryFormId(inventoryFormDTO.getId());
                List<EmployeeDTOV2> employeeDTOV2List = new ArrayList<>();
                for (Integer id : employeeIdList) {
                    Optional<EmployeeEntity> employeeCheck = employeeRepository.findById(id);
                    if (employeeCheck.isPresent()) {
                        EmployeeEntity employee = employeeCheck.get();
                        EmployeeDTOV2 employeeDTOV2 = new EmployeeDTOV2();
                        employeeDTOV2.setEmployeeCode(employee.getEmployeeCode());
                        employeeDTOV2.setEmployeeName(employee.getEmployeeName());
                        employeeDTOV2.setEmployeePhone(employee.getEmployeePhone());
                        employeeDTOV2.setEmployeeEmail(employee.getEmployeeEmail());
                        employeeDTOV2.setEmployeePosition(employee.getEmployeePosition());
                        employeeDTOV2List.add(employeeDTOV2);
                    }
                }
                inventoryFormDTO.setParticipants(employeeDTOV2List);
            }
        );
        return new PageResponse().data(inventoryFormDTOS.getContent()).dataCount(inventoryFormDTOS.getTotalElements()).success();
    }

    //TODO DONE
    public CommonResponse updateInventoryForm(InventoryFormDTO inventoryFormDTO) {
        InventoryFormEntity inventoryFormEntity = inventoryFormRepository.findById(inventoryFormDTO.getId()).orElse(null);
        if (inventoryFormEntity == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        inventoryFormMapper.updateFromDTO(inventoryFormEntity, inventoryFormDTO);
        inventoryFormRepository.save(inventoryFormEntity);
        // thay đổi trạng thái yêu cầu theo trạng thái phiếu
        InventoryRequestEntity inventoryRequestEntity = inventoryRequestRepository.findById(inventoryFormEntity.getInventoryRequestId()).orElse(null);
        if (inventoryFormEntity.getStatus() == 3) {
            inventoryRequestEntity.setStatus(4);
        } else if (inventoryFormEntity.getStatus() == 0) {
            inventoryRequestEntity.setStatus(1);
        } else {
            inventoryRequestEntity.setStatus(3);
        }
        inventoryRequestRepository.save(inventoryRequestEntity);
        List<Integer> newIdList = new ArrayList<>();
        // sửa danh sách nhân viên
        for (EmployeeDTOV2 i : inventoryFormDTO.getParticipants()) {
            InventoryFormEmployeeEntity inventoryFormEmployeeEntity = new InventoryFormEmployeeEntity();
            inventoryFormEmployeeEntity.setInventoryFormId(inventoryFormEntity.getId());
            inventoryFormEmployeeEntity.setEmployeeId(i.getId());
            inventoryFormEmployeeRepository.save(inventoryFormEmployeeEntity);
            newIdList.add(i.getId());
        }
        // xóa nhân viên ko có trong danh sách nv mới
        for (Integer id : inventoryFormEmployeeRepository.getByInventoryFormId(inventoryFormEntity.getId())) {
            if (!newIdList.contains(id)) {
                inventoryFormEmployeeRepository.delete(inventoryFormEmployeeRepository.findByInventoryFormIdAndEmployeeId(inventoryFormEntity.getId(), id));
            }
        }
        // sửa item
        for (InventoryFormItemDTO i : inventoryFormDTO.getItemList()) {
            if (i.getId() != null) {
                InventoryFormItemEntity item = inventoryFormItemRepository.findById(i.getId()).orElse(null);
                item.setInventoryFormCode(i.getInventoryFormCode());
                item.setAuditQuantity(i.getAuditQuantity());
                item.setRemainQuantity(i.getRemainQuantity());
                item.setDifferenceQuantity(i.getDifferenceQuantity());
                item.setItemName(i.getItemName());
                item.setProductCode(i.getProductCode());
                item.setUom(i.getUom());

                inventoryFormItemRepository.save(item);
            }
        }
        businessLogService.insertUpdateLog(Constants.FUNCTION.LIST_INVENTORY_FORM, businessLogService.toUpdateLogDetail(inventoryFormEntity, inventoryFormMapper.toEntity(inventoryFormDTO)));
        return new CommonResponse().success();
    }

    /*
    xử lý chênh lệch
    tất cả item cần xuất kho cho vào 1 phiếu xuất kho
    tất cả item cần nhập kho cho vào 1 phiếu nhập kho
     */
//    public void updateInventoryStatus() {
//        List<InventoryFormEntity> inventoryFormEntity = inventoryFormRepository.getAllByIsActiveTrueAndIsProcessedFalse();
//        //duyệt các phiếu cần xử lý
//        for (InventoryFormEntity i : inventoryFormEntity) {
//            if (i.getStatus() == 0 && i.getStatus() == 1) continue;
//            GrnEntity grnEntity = grnRepository.findByInventoryFormCodeAndIsActiveTrue(i.getInventoryFormCode());
//            GdnEntity gdnEntity = gdnRepository.findByInventoryFormCodeAndIsActiveTrue(i.getInventoryFormCode());
//            List<ItemEntity> itemEntities1 = itemRepository.findAllByInventoryFormCodeAndInventoryStatusAndIsActiveTrue(i.getInventoryFormCode(), 1);
//            // nếu phiếu xong thì cập nhật trạng thái xử lý cho item
//            if (itemEntities1 != null && grnEntity != null && grnEntity.getStatus() == 2) {
//                itemEntities1.forEach(
//                    itemEntity -> {
//                        itemEntity.setInventoryStatus(3);//xử lý: nhập kho, hoàn thành
//                    }
//                );
//                itemRepository.saveAll(itemEntities1);
//            }
//            List<ItemEntity> itemEntities2 = itemRepository.findAllByInventoryFormCodeAndInventoryStatusAndIsActiveTrue(i.getInventoryFormCode(), 2);
//            if (itemEntities2 != null && gdnEntity != null && gdnEntity.getStatus() == 2) {
//                itemEntities2.forEach(
//                    itemEntity -> {
//                        itemEntity.setInventoryStatus(4);//xử lý: xuất kho, hoàn thành
//                    }
//                );
//                itemRepository.saveAll(itemEntities2);
//            }
//            // nếu phiếu đã hoàn thành hoặc ko có item cần sử lý thì "Đã sử lý" true
//            if ((itemEntities1.isEmpty() || (grnEntity != null && grnEntity.getStatus() == 2))
//                && (itemEntities2.isEmpty() || (gdnEntity != null && gdnEntity.getStatus() == 2))
//            ) {
//                i.setIsProcessed(true);
//                inventoryFormRepository.save(i);
//            }
//        }
//    }
    //TODO DONE
    public CommonResponse deleteInventoryForm(Integer id) {
        InventoryFormEntity inventoryFormEntity = inventoryFormRepository.findById(id).orElse(null);
        inventoryFormEntity.setIsActive(false);
        inventoryFormRepository.save(inventoryFormEntity);
        businessLogService.insertDeleteLog(Constants.FUNCTION.LIST_INVENTORY_FORM, toDeletionLogDetail(inventoryFormEntity));
        return new CommonResponse().success();
    }

    public <T> List<WmsBusinessDetailLogEntity> toDeletionLogDetail(T entity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(entity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).lastValue(field.get(entity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    @Transactional
    public CommonResponse importItemForInventoryAudit(MultipartFile file) throws IOException, ParseException {
//        InventoryFormDTO inventoryFormDTO = inventoryFormRepository.getTheLatest();
        List<ItemDTO> itemDTOS = excelHandle.readItemFromExcel(file.getInputStream());
        InventoryFormEntity inventoryFormEntity = inventoryFormRepository.findById(itemDTOS.get(0).getId()).orElse(null);
        for (ItemDTO i : itemDTOS) {
            if (i.getId() != null) {
                InventoryFormItemEntity item = inventoryFormItemRepository.findById(i.getId()).orElse(null);
                item.setInventoryFormCode(i.getInventoryFormCode());
                item.setAuditQuantity(i.getAuditQuantity());
                item.setRemainQuantity(i.getRemainQuantity());
                item.setDifferenceQuantity(i.getDifferenceQuantity());
                item.setItemName(i.getItemName());
                item.setProductCode(i.getProductCode());
                item.setUom(i.getUom());
                if (
                    i.getAuditQuantity() > i.getRemainQuantity()
                ) {
                    i.setDifferenceQuantity(i.getAuditQuantity() - i.getRemainQuantity());
                    i.setInventoryStatus(1);//xử lý: nhập kho, chưa hoàn thành
                } else if (
                    i.getAuditQuantity() < i.getRemainQuantity()
                ) {
                    i.setDifferenceQuantity(i.getRemainQuantity() - i.getAuditQuantity());
                    i.setInventoryStatus(2);//xử lý: xuất kho, chưa hoàn thành
                } else {
                    i.setInventoryStatus(0);
                    i.setDifferenceQuantity(0.0);
                }
                inventoryFormItemRepository.save(item);
            }
        }
//        itemRepository.saveAll(itemMapper.toEntity(itemDTOS));
        return new CommonResponse().success();
    }

    @Transactional
    public void exportItemInInventoryForm(HttpServletResponse response, PageFilterInput<ItemDTO> input) throws IOException {
        PageResponse<List<ItemDTO>> pageResponse = itemService.getItemForInventory(input);
        XSSFWorkbook workbook = excelHandle.writeItemToExcel(pageResponse.getData());
        ServletOutputStream ops = response.getOutputStream();
        workbook.write(ops);
        workbook.close();
        ops.close();
    }

    // cập nhật trạng thái phiếu
    public CommonResponse changeStatus(Integer status, InventoryFormDTO inventoryFormDTO) {
        InventoryFormEntity inventoryFormEntity = inventoryFormRepository.findById(inventoryFormDTO.getId()).orElse(null);
        System.err.println(inventoryFormDTO.getId());
        if (inventoryFormEntity == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        inventoryFormEntity.setRefusalReason(inventoryFormDTO.getRefusalReason());
        inventoryFormEntity.setRecallReason(inventoryFormDTO.getRecallReason());
        inventoryFormEntity.setConclusion(inventoryFormDTO.getConclusion());
        inventoryFormEntity.setStatus(status);
        inventoryFormEntity.setIsProcessed(true);
        inventoryFormRepository.save(inventoryFormEntity);
        InventoryRequestEntity inventoryRequestEntity = inventoryRequestRepository.findById(inventoryFormEntity.getInventoryRequestId()).orElse(null);
        if (inventoryFormEntity.getStatus() == 3) {
            inventoryRequestEntity.setStatus(4);
        } else if (inventoryFormEntity.getStatus() == 0) {
            inventoryRequestEntity.setStatus(1);
        } else {
            inventoryRequestEntity.setStatus(3);
        }
        inventoryRequestRepository.save(inventoryRequestEntity);
        return new CommonResponse<>().success();
    }
}
