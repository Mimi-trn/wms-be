package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.LocationRepository;
import com.facenet.wms.repository.LocationWarehouseRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.LocationMapper;
import com.facenet.wms.service.utils.Constants;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LocationService {

    @Autowired
    LocationRepository locationRepository;

    @Autowired
    LocationMapper locationMapper;

    @Autowired
    BusinessLogService businessLogService;

    @Autowired
    LocationWarehouseRepository locationWarehouseRepository;

    @Autowired
    private EntityManager entityManager;

    //TODO DONE
    @Transactional
    public CommonResponse createLocation(LocationDTO locationDTO) {
        LocationEntity locationEntity = locationMapper.toEntity(locationDTO);
        if (locationRepository.existsAllByLocationNameAndWarehouseCode(locationDTO.getLocationName(), locationDTO.getWarehouseCode())) {
            return new CommonResponse()
                .message(
                    "vị trí " +
                    locationDTO.getLocationName().toUpperCase() +
                    " của kho " +
                    locationDTO.getWarehouseCode().toUpperCase() +
                    " đã tồn tại"
                )
                .isOk(false);
        } else if (locationDTO.getLocationName().isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "location name");
        }
        if (locationDTO.getParent() > 0) {
            LocationEntity parent = locationRepository.findById(locationDTO.getParent()).orElse(null);
            parent.setHasChild(true);
            locationRepository.save(parent);
        } else {
            locationEntity.setParent(0);
        }
        if (locationDTO.getWarehouseCodeList().size() != 0 && locationDTO.getParent() > 0) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.param");
        }
        if (locationDTO.getHasChild() == null) locationEntity.setHasChild(false);
        locationRepository.save(locationEntity);
        System.err.println(locationEntity.getId());
        if (locationDTO.getParent() > 0) {
            LocationEntity parent = locationRepository.findById(locationDTO.getParent()).orElse(null);
            locationEntity.setLocationCode(parent.getLocationCode() + "." + locationEntity.getId().toString());
            locationEntity.setDescription(locationDTO.getLocationName() + "/ " + parent.getDescription());
            locationEntity.setLocationName(locationDTO.getLocationName().toUpperCase() + " / " + parent.getLocationName());
            locationEntity.setWarehouseCode(parent.getWarehouseCode());
            locationEntity.setStoreId(parent.getStoreId());
        } else {
            locationEntity.setLocationCode("VT" + locationEntity.getId().toString());
            locationEntity.setWarehouseCode(locationDTO.getWarehouseCode());
            locationEntity.setDescription(locationDTO.getLocationName());
            locationEntity.setStoreId(locationEntity.getId());
            locationEntity.setLocationName(locationDTO.getLocationName().toUpperCase());
        }
        locationRepository.save(locationEntity);
        if (locationDTO.getWarehouseCode() != null) {
            LocationWarehouseEntity locationWarehouseEntity = new LocationWarehouseEntity(
                locationEntity.getId(),
                locationDTO.getWarehouseCode()
            );
            locationWarehouseRepository.save(locationWarehouseEntity);
        }
        return new CommonResponse<>().success();
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(LocationEntity locationEntity) {
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : locationEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(locationEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(locationEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public CommonResponse getLocation(PageFilterInput<LocationDTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());
        Page<LocationEntity> locationEntities = locationRepository.getLocation(input, pageable);
        List<LocationDTO> locationDTOS = locationMapper.toDto(locationEntities.getContent());
        for (LocationDTO locationDTO1 : locationDTOS) {
            List<LocationWarehouseEntity> list = locationWarehouseRepository.findAllByLocationId(locationDTO1.getId());
            List<String> warehouseCodeList = new ArrayList<>();
            for (LocationWarehouseEntity l : list) {
                warehouseCodeList.add(l.getWarehouseCode());
            }
            locationDTO1.setWarehouseCodeList(warehouseCodeList);
        }
        return new PageResponse().data(locationDTOS).dataCount(locationDTOS.size()).success();
    }

    @Transactional
    public ResponseEntity<CommonResponse> getLocationList(PageFilterInput<WarehouseDTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());
        QWarehouseEntity qWarehouseEntity = QWarehouseEntity.warehouseEntity;
        QLocationEntity qLocationEntity = QLocationEntity.locationEntity;
        QLocationWarehouseEntity qLocationWarehouseEntity = QLocationWarehouseEntity.locationWarehouseEntity;
        JPAQuery<WarehouseDTO> queryWarehouse = new JPAQuery<>(entityManager);
        queryWarehouse
            .select(
                new QWarehouseDTO(
                    qWarehouseEntity.warehouseId,
                    qWarehouseEntity.warehouseCode,
                    qWarehouseEntity.warehouseName,
                    qWarehouseEntity.description,
                    qWarehouseEntity.status,
                    Expressions.constant(true)
                )
            )
            .from(qWarehouseEntity)
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize());
        BooleanBuilder booleanBuilderWarehouse = new BooleanBuilder();
        booleanBuilderWarehouse.and(qWarehouseEntity.isActive.isTrue());

        // search common
        if (input.getCommon() != null) {
            String common = input.getCommon().toLowerCase();
            booleanBuilderWarehouse.and(
                qWarehouseEntity.warehouseCode
                    .toLowerCase()
                    .contains(common)
                    .or(qWarehouseEntity.warehouseName.toLowerCase().contains(common))
            );
        }

        List<WarehouseDTO> warehouseList = queryWarehouse.where(booleanBuilderWarehouse).fetch();

        // lấy vị trí của từng kho
        for (WarehouseDTO warehouse : warehouseList) {
            List<Integer> locationIdList = new JPAQuery<>(entityManager)
                .select(qLocationWarehouseEntity.locationId)
                .from(qLocationWarehouseEntity)
                .where(qLocationWarehouseEntity.warehouseCode.eq(warehouse.getWarehouseCode()))
                .fetch();

            JPAQuery<LocationDTO> queryLocation = new JPAQuery<>(entityManager);
            queryLocation
                .select(new QLocationDTO(qLocationEntity.id, qLocationEntity.locationCode, qLocationEntity.locationName))
                .from(qLocationEntity);
            BooleanBuilder booleanBuilderLocation = new BooleanBuilder();
            booleanBuilderLocation.and(qLocationEntity.id.in(locationIdList)).and(qLocationEntity.isActive.isTrue());

            warehouse.setLocationList(queryLocation.where(booleanBuilderLocation).fetch());
        }

        Page<WarehouseDTO> warehousePage = new PageImpl<>(warehouseList, pageable, queryWarehouse.fetchCount());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse().errorCode("00").isOk(true).message("success").data(warehousePage));
    }

    public CommonResponse getStock(PageFilterInput<StockDTO> input) {
        Pageable pageable = input.getPageSize() == 0 ? Pageable.unpaged() : PageRequest.of(input.getPageIndex(), input.getPageSize());
        Page<StockDTO> page = locationRepository.getStockInStore(input, pageable);
        return new PageResponse().data(page.getContent()).dataCount(page.getTotalElements()).success();
    }

    public ResponseEntity<?> getSmallestLocationList(PageFilterInput<LocationDTO> input) {
        Page<LocationDTO> locationDTOS = locationRepository.getSmallestLocation(input);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<LocationDTO>>(locationDTOS.getTotalElements()).success().data(locationDTOS.getContent()));
    }

    public PageResponse getSmallestLocation(Integer storeId, List<LocationDTO> smallestLocationList) {
        List<LocationEntity> childLocationList = locationRepository.findAllByParentAndIsActiveTrue(storeId);
        for (LocationEntity l : childLocationList) {
            if (l.getHasChild() == true) {
                CommonResponse commonResponse = getSmallestLocation(l.getId(), smallestLocationList);
            } else {
                smallestLocationList.add(locationMapper.toDto(l));
            }
        }
        return new PageResponse().data(smallestLocationList).dataCount(smallestLocationList.size()).success();
    }

    public CommonResponse updateLocation(LocationDTO locationDTO) {
        LocationEntity locationEntity = locationRepository.findById(locationDTO.getId()).orElse(null);
        if (locationEntity != null) {
            locationMapper.updateFromDTO(locationEntity, locationDTO);
        }
        locationRepository.save(locationEntity);
        businessLogService.insertUpdateLog(
            Constants.FUNCTION.DIRGRAM_WAREHOUSE,
            businessLogService.toUpdateLogDetail(locationEntity, locationMapper.toEntity(locationDTO))
        );
        return new CommonResponse().success();
    }

    public CommonResponse deleteLocation(Integer locationId) {
        LocationEntity locationEntity = locationRepository.findById(locationId).orElse(null);
        if (locationEntity != null) {
            locationEntity.setIsActive(false);
            locationRepository.save(locationEntity);
            List<LocationWarehouseEntity> list = locationWarehouseRepository.findAllByLocationId(locationEntity.getId());
            locationWarehouseRepository.deleteAll(list);
        }
        if (locationEntity.getParent() > 0) {
            List<LocationEntity> locationEntities = locationRepository.findAllByParentAndIsActiveTrue(locationEntity.getParent());
            if (locationEntities.size() == 0) {
                LocationEntity parent = locationRepository.findById(locationEntity.getParent()).orElse(null);
                parent.setHasChild(false);
                locationRepository.save(parent);
            }
        }
        businessLogService.insertDeleteLog(Constants.FUNCTION.DIRGRAM_WAREHOUSE, businessLogService.toDeletionLogDetail(locationEntity));
        return new CommonResponse<>().success();
    }

    public CommonResponse<?> deleteLocationByLocationCode(String locationCode) {
        LocationEntity locationEntity = locationRepository.findByLocationCodeAndIsActiveTrue(locationCode);
        if (locationEntity == null) {
            return new CommonResponse<>().errorCode("404").message("Vị trí không tồn tại").isOk(false);
        }
        // check tồn kho theo vị trí
        QStockLocationEntity qStockLocationEntity = QStockLocationEntity.stockLocationEntity;
        JPAQuery<StockLocationDTO> query = new JPAQuery<>(entityManager);
        query
            .select(qStockLocationEntity)
            .from(qStockLocationEntity)
            .where(qStockLocationEntity.locationCode.eq(locationCode).and(qStockLocationEntity.stockLocationQuantity.gt(0)));

        if (query.fetch() != null && !query.fetch().isEmpty()) {
            return new CommonResponse<>().message("Vị trí đang có hàng tồn kho, không thể xóa").isOk(false);
        }

        locationEntity.setIsActive(false);
        locationRepository.save(locationEntity);
        return new CommonResponse<>().success("Xóa vị trí thành công");
    }

    public ResponseEntity<?> getLocationHaveProduct(String productCode, Integer locationWarehouseId) {
        List<LocationDTO> locationList = locationMapper.toDto(
            locationRepository.findAllLocationHaveProduct(productCode, locationWarehouseId)
        );
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success().data(locationList));
    }
}
