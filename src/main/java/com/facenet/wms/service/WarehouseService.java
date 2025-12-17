package com.facenet.wms.service;

import com.facenet.wms.domain.QWarehouseEntity;
import com.facenet.wms.domain.WarehouseEntity;
import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import com.facenet.wms.repository.WarehouseRepository;
import com.facenet.wms.repository.custom.WarehouseCustomRepository;
import com.facenet.wms.service.dto.QWarehouseDTO;
import com.facenet.wms.service.dto.WarehouseDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.WarehouseMapper;
import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Field;
import java.util.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WarehouseService {

    private static final Logger logger = LoggerFactory.getLogger(WarehouseService.class);

    @Autowired
    private WarehouseRepository warehouseRepository;

    private final WarehouseCustomRepository warehouseCustomRepository;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private BusinessLogService businessLogService;

    @Autowired
    private EntityManager entityManager;

    public WarehouseService(WarehouseCustomRepository warehouseCustomRepository) {
        this.warehouseCustomRepository = warehouseCustomRepository;
    }

    public ResponseEntity<?> getListWarehouse(PageFilterInput<WarehouseDTO> input) {
        if (input.getPageSize() == null || input.getPageIndex() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Input data is invalid"));
        }

        Pageable pageable = input.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(input.getPageIndex(), input.getPageSize(), Sort.Direction.DESC, "status");

        if (StringUtils.isEmpty(input.getSortProperty()) && input.getPageSize() != 0) {
            pageable =
                PageRequest.of(
                    input.getPageIndex(),
                    input.getPageSize(),
                    Sort.Direction.valueOf(input.getSortOrder()),
                    input.getSortProperty()
                );
        }

        Page<WarehouseEntity> listWarehouse = warehouseCustomRepository.getAll(input, pageable);

        List<WarehouseDTO> pageResult = warehouseMapper.toDto(listWarehouse.getContent());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<WarehouseDTO>>(listWarehouse.getTotalElements()).success().data(pageResult));
    }

    //TODO DONE
    public ResponseEntity<?> createWareHouse(WarehouseDTO input) {
        if (input.getWarehouseName() == null) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Tên kho không được để trống", false));
        }
        WarehouseEntity warehouse = warehouseRepository.findByWarehouseNameAndIsActiveTrue(input.getWarehouseName());
        if (warehouse != null ) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Tên kho không được trùng", false));
        }
        if (StringUtils.isEmpty(input.getWarehouseCode())) {
            input.setWarehouseCode(
                "KHO-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase()
            );
        }
        input.setStatus(Constants.WAREHOUSE.STATUS.ACTIVE);
        warehouseRepository.save(warehouseMapper.toEntity(input));
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Thêm mới kho thành công"));
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(WarehouseEntity warehouseEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : warehouseEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(warehouseEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(warehouseEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public ResponseEntity<?> updateWarehouse(WarehouseDTO input, String code) {
        List<WarehouseEntity> listWarehouse = warehouseRepository.findByWarehouseCodeAndIsActiveTrue(code);
        if (input.getWarehouseName() == null) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "Tên kho không được để trống", false));
        }
        if (listWarehouse.size() == 0) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "kho không tồn tại", false));
        }
        if (warehouseRepository.existsByWarehouseNameAndStatus(input.getWarehouseName()) == 1) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400", "kho đã tồn tại", false));
        }
        warehouseRepository
            .findById(listWarehouse.get(0).getId())
            .ifPresent(warehouse -> {
                warehouse.setWarehouseName(input.getWarehouseName());
                warehouse.setDescription(input.getDescription());
            });

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Cập nhật kho thành công"));
    }

    public ResponseEntity<?> deleteWarehouse(String code) {
        List<WarehouseEntity> listWarehouse = warehouseRepository.findByWarehouseCodeAndIsActiveTrue(code);
        if (listWarehouse.size() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Warehouse id not exist"));
        }
        if (listWarehouse.get(0).getStatus() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Warehouse has deleted"));
        }
        warehouseRepository
            .findById(listWarehouse.get(0).getId())
            .ifPresent(warehouse -> {
                warehouse.setStatus(0);
            });
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Tạm ngưng kho thành công"));
    }

    public ResponseEntity<?> activeWarehouse(String code) {
        List<WarehouseEntity> listWarehouse = warehouseRepository.findByWarehouseCodeAndIsActiveTrue(code);
        if (listWarehouse.size() == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Warehouse id not exist"));
        }

        warehouseRepository
            .findById(listWarehouse.get(0).getId())
            .ifPresent(warehouse -> {
                warehouse.setStatus(1);
            });
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Đổi trạng thái thành công"));
    }

    public ResponseEntity<?> getAllWarehouseAvailable() {
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        JPAQuery<WarehouseDTO> query = new JPAQuery<>(entityManager);
        query
            .select(
                new QWarehouseDTO(
                    qWarehouseEntity.warehouseId,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.description,
                    qWarehouseEntity.status,
                    Expressions.constant(true)
                )
            )
            .from(qWarehouseEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qWarehouseEntity.isActive.isTrue());

        List<WarehouseDTO> listWarehouse = query.fetch();
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success().data(listWarehouse));
    }

    public ResponseEntity<?> setWarehouseActive(Integer id) {
        if (id == null) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "warehouseId");
        }
        WarehouseEntity warehouseEntity = warehouseRepository.findByIdAndIsActiveTrue(id);
        warehouseEntity.setStatus(Constants.WAREHOUSE.STATUS.ACTIVE);
        warehouseRepository.save(warehouseEntity);
        return ResponseEntity.ok().body(new CommonResponse<>().success(Message.WAREHOUSE.SET_ACTIVE_SUCCESS));
    }
}
