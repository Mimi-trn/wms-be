package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.ItemRepository;
import com.facenet.wms.repository.LocationPackageRepository;
import com.facenet.wms.repository.PackageRepository;
import com.facenet.wms.repository.custom.PackageCustomRepository;
import com.facenet.wms.service.dto.ApsMksItemsDTO;
import com.facenet.wms.service.dto.LocationPackageDTO;
import com.facenet.wms.service.dto.PackageDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.LocationPackageMapper;
import com.facenet.wms.service.mapper.PackageMapper;
import com.facenet.wms.service.utils.Constants;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PackageService {

    private final Logger log = LoggerFactory.getLogger(PackageService.class);

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private PackageCustomRepository packageCustomRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private BusinessLogService businessLogService;

    @Autowired
    private PackageMapper packageMapper;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private LocationPackageMapper locationPackageMapper;

    public ResponseEntity<?> getAll(PageFilterInput<PackageDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<PackageDTO> result = packageCustomRepository.getAll(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<PackageDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    //TODO: Bổ sung validate số lượng hàng khi chia có lớn hơn số lượng thực nhập
    // Số lượng hàng mỗi kiện = null => chia đều
    public ResponseEntity<?> createPackage(PackageDTO packageDTO) {
        if (!packageDTO.isValid()) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>().result(
                    "400",
                    "Vui lòng nhập đầy đủ thông tin",
                    false));
        }
        ItemEntity itemEntity = itemRepository.
            findByIdAndIsActiveTrue(packageDTO.getItemId());
        if (itemEntity == null) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>().result(
                    "404",
                    "Hàng hóa trong phiếu không tồn tại",
                    false));
        }
        if (packageRepository.existsByItemIdAndItemQuantityAndIsActiveTrue(
            packageDTO.getItemId(), packageDTO.getItemQuantity()
        )) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>().result(
                    "400",
                    "Số lượng hàng mỗi kiện được nhập đã tồn tại",
                    false));
        }
        if (packageDTO.getItemQuantity() > itemEntity.getActualQuantity()) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>().result(
                    "400",
                    "Số lượng không được lớn hơn số lượng thực nhập: " + itemEntity.getActualQuantity(),
                    false));
        }
        PackageEntity packageEntity = packageMapper.toEntity(packageDTO);
        packageRepository.save(packageEntity);
        businessLogService.insertInsertionLog(Constants.FUNCTION.DIRGRAM_WAREHOUSE,toDetailLog(packageMapper.toEntity(packageDTO)));
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Thêm kiện mới thành công"));
    }

    private List<WmsBusinessDetailLogEntity> toDetailLog(PackageEntity packageEntity){
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : packageEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(packageEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(packageEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    private List<WmsBusinessDetailLogEntity> toDetailLogV2(LocationPackageEntity locationPackageEntity){
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : locationPackageEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(locationPackageEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(locationPackageEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }
    public ResponseEntity<?> updatePackage(PackageDTO packageDTO) {
        PackageEntity packageEntity = packageRepository.findByIdAndIsActiveTrue(packageDTO.getId());
        if (packageEntity == null) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>().result(
                    "404",
                    "kiện không tồn tại",
                    false));
        }
        ItemEntity itemEntity = itemRepository.
            findByIdAndIsActiveTrue(packageEntity.getItemId());
        if (itemEntity == null) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>().result(
                    "404",
                    "Hàng hóa trong phiếu không tồn tại",
                    false));
        }
        if (packageDTO.getPackageQuantity() != null) {
            packageEntity.setPackageQuantity(packageDTO.getPackageQuantity());
        }
        if (packageDTO.getItemQuantity() != null) {
            if (packageDTO.getItemQuantity() > itemEntity.getActualQuantity()) {
                return ResponseEntity.status(HttpStatus.OK)
                    .body(new CommonResponse<>().result(
                        "400",
                        "Số lượng không được lớn hơn số lượng thực nhập: " + itemEntity.getActualQuantity(),
                        false));
            }
            packageEntity.setItemQuantity(packageDTO.getItemQuantity());
        }
        packageRepository.save(packageEntity);
        businessLogService.insertUpdateLog(Constants.FUNCTION.DIRGRAM_WAREHOUSE,businessLogService.toUpdateLogDetail(packageEntity,packageMapper.toEntity(packageDTO)));
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Cập nhật kiện thành công"));
    }

    public ResponseEntity<?> deletePackage(Integer id) {
        PackageEntity packageEntity = packageRepository.findByIdAndIsActiveTrue(id);
        if (packageEntity == null) {
            return ResponseEntity.status(HttpStatus.OK)
                .body(new CommonResponse<>().result(
                    "404",
                    "kiện không tồn tại",
                    false));
        }
        packageEntity.setIsActive(false);
        packageRepository.save(packageEntity);
        businessLogService.insertDeleteLog(Constants.FUNCTION.DIRGRAM_WAREHOUSE,businessLogService.toDeletionLogDetail(packageEntity));
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Xóa kiện thành công"));
    }

    public CommonResponse getLocationPackageList(PageFilterInput<LocationPackageDTO> input){
        Pageable pageable = input.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(input.getPageIndex(), input.getPageSize());
        Page<LocationPackageDTO> locationPackageDTOS = locationPackageRepository.getAll(input, pageable);
        return new PageResponse<List<LocationPackageDTO>>().data(locationPackageDTOS.getContent()).dataCount(locationPackageDTOS.getTotalElements()).success();
    }

    //Gán vị trí vào kiện hàng
    //Thay đổi status của kiện thành đã gán vị trí
    //Đổi status kiện đã gán vị trí thành chưa lưu kho
    //TODO DONE
    public ResponseEntity assignLocationToPackage(List<LocationPackageDTO> locationPackageDTOS) {
        LocationPackageEntity locationPackage;
        PackageEntity packageEntity;
        for (LocationPackageDTO locationPackageDTO: locationPackageDTOS) {
            if (!locationPackageDTO.isValid()) {
                return ResponseEntity.status(HttpStatus.OK)
                    .body(new CommonResponse<>().result(
                        "400",
                        "Vui lòng nhập đầy đủ thông tin",
                        false));
            }
            locationPackage = locationPackageRepository.findByLocationIdAndPackageId(
                locationPackageDTO.getLocationId(),
                locationPackageDTO.getPackageId());
            if (locationPackage == null) {
                locationPackage = locationPackageMapper.toEntity(locationPackageDTO);
            } else {
                locationPackage.setPackageQuantity(locationPackageDTO.getPackageQuantity());
            }
            packageEntity = packageRepository.findByIdAndIsActiveTrue(locationPackageDTO.getPackageId());
            packageEntity.setStatus(Constants.PACKAGE_STATUS_LOCATION_ASSIGNED);
            packageRepository.save(packageEntity);
            locationPackageRepository.save(locationPackage);
            businessLogService.insertInsertionLog("Gán vị trí kho cho hàng hóa",toDetailLogV2(locationPackageMapper.toEntity(locationPackageDTO)));
        }
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Gán vị trí thành công"));
    }

    public void updateQuantityAfterAprroveGdn(ExportItemLocationPackageEntity exportPackage) {
        LocationPackageEntity locationPackage = locationPackageRepository.findById(exportPackage.getLocationPackageId());
        if (locationPackage == null) {
            throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        }
        PackageEntity packageEntity = packageRepository.findByIdAndIsActiveTrue(locationPackage.getPackageId());
        if (locationPackage == null) {
            throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        }
        locationPackage.setPackageQuantity(locationPackage.getPackageQuantity() - exportPackage.getExportPackageQuantity());
        packageEntity.setPackageQuantity(packageEntity.getPackageQuantity() - exportPackage.getExportPackageQuantity());
        locationPackageRepository.save(locationPackage);
    }

    public ResponseEntity<?> getPackageByIdForStorageRequest(Integer id) {
        if (id == null) {
            return ResponseEntity
                .status(HttpStatus.OK).body(
                    new CommonResponse<>()
                        .result("400", "Vui lòng nhập đầy đủ thông tin", false)
                );
        }
        PackageDTO packageDTO = packageCustomRepository.getPackageByIdForStorageRequest(id);
        return ResponseEntity
            .status(HttpStatus.OK).body(
                new CommonResponse<>().success().data(packageDTO));
    }

    public ResponseEntity<?> getWoProductListImport() {
        //TODO query tất cả kiện thuộc GRN có woCode = param và import type = 2
        // Group lại theo mã hàng hóa
        List<ApsMksItemsDTO> itemsDTOList = packageCustomRepository.getTotalProductImportQuantityGroupByWoCodeAps();
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(itemsDTOList));
    }
}
