package com.facenet.wms.service;

import com.facenet.wms.domain.GrnEntity;
import com.facenet.wms.domain.LocationPackageEntity;
import com.facenet.wms.domain.PackageEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.GrnCustomRepository;
import com.facenet.wms.repository.custom.PackageCustomRepository;
import com.facenet.wms.service.dto.GrnMobileV1DTO;
import com.facenet.wms.service.dto.LocationPackageDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.mapper.GrnEntityMapper;
import com.facenet.wms.service.mapper.ItemMapper;
import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.repository.ItemRepository;
import com.facenet.wms.repository.LocationPackageRepository;
import com.facenet.wms.repository.LocationRepository;
import com.facenet.wms.service.dto.LocationDTO;
import com.facenet.wms.service.dto.PackageDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.LocationMapper;
import com.facenet.wms.service.mapper.PackageMapper;
import com.facenet.wms.service.utils.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class StorageRequestService {

    private static final Logger logger = LoggerFactory.getLogger(StorageRequestService.class);

    @Autowired
    private GrnRepository grnRepository;

    @Autowired
    private GrnCustomRepository grnCustomRepository;

    @Autowired
    private GrnEntityMapper grnEntityMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private ImportRequestRepository importRequestRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemService itemService;

    @Autowired
    private ImportRequestService importRequestService;

    @Autowired
    private PackageCustomRepository packageCustomRepository;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private LocationMapper locationMapper;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private PackageMapper packageMapper;

    public StorageRequestService() {}

    public ResponseEntity<?> getGrnListMobileV1(PageFilterInput<GrnMobileV1DTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<GrnMobileV1DTO> result = grnCustomRepository.getListMobileV1(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<GrnMobileV1DTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<?> getStorageRequestDetail(String code) {
        if (StringUtils.isEmpty(code)) {
            return ResponseEntity
                .status(HttpStatus.OK).body(
                    new CommonResponse<>()
                        .result("400", "Vui lòng nhập đầy đủ thông tin", false)
                );
        }
        GrnMobileV1DTO grnMobileV1DTO = grnCustomRepository.getDetailMobileV1(code);
        List<PackageDTO> packageList = packageCustomRepository.getListByGrnCodeMobileV1(code);
        grnMobileV1DTO.setPackageList(packageList);
        return ResponseEntity
            .status(HttpStatus.OK).body(
                new CommonResponse<>().success().data(grnMobileV1DTO));
    }

    /**
     * Cập nhật số lượng kiện đã lưu kho.
     * Sau khi cập nhật, kiểm tra nếu không còn tồn hàng chưa lưu kho thì cập nhật trạng thái phiếu
     * @param locationPackageDTOS
     * @return
     */
    public ResponseEntity putawayPackage(List<LocationPackageDTO> locationPackageDTOS) {
        LocationPackageEntity locationPackage;
        Integer newPutawayQuantity;
        for (LocationPackageDTO locationPackageDTO: locationPackageDTOS) {
            if (locationPackageDTO.getLocationId() == null ||
            locationPackageDTO.getPackageId() == null ||
            locationPackageDTO.getPutawayQuantity() == null) {
                return ResponseEntity.status(HttpStatus.OK)
                    .body(new CommonResponse<>().result(
                        "400",
                        "Vui lòng nhập đầy đủ thông tin",
                        false));
            }
            locationPackage = locationPackageRepository.findByLocationIdAndPackageId(
                locationPackageDTO.getLocationId(),
                locationPackageDTO.getPackageId());
            newPutawayQuantity = locationPackage.getPutawayQuantity() + locationPackageDTO.getPutawayQuantity();
            if (newPutawayQuantity > locationPackage.getPackageQuantity()) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.quantity", "putaway quantity");
            }
            locationPackage.setPutawayQuantity(locationPackage.getPutawayQuantity() + locationPackageDTO.getPutawayQuantity());
            locationPackageRepository.save(locationPackage);
        }
        PackageEntity packageEntity = packageRepository.findByIdAndIsActiveTrue(locationPackageDTOS.get(0).getPackageId());
        GrnEntity grnEntity = grnRepository.findByGrnCode(packageEntity.getGrnCode());
        if (!locationPackageRepository.isLocationPackageNotPutawayExists(grnEntity.getGrnCode())) {
            grnEntity.setImportStatus(Constants.GRN_IMPORTED);
        }
        grnRepository.save(grnEntity);
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Gán vị trí thành công"));
    }

    public CommonResponse findLocationtoStore(String storageRequestCode, Integer pageIndex, Integer pageSize){
        Pageable pageable = pageSize == 0
            ? Pageable.unpaged()
            : PageRequest.of(pageIndex, pageSize);

        Page<LocationEntity> locationList = packageRepository.findLocationCodeByStorageRequestCode(storageRequestCode, pageable);
        List<LocationDTO> result = locationMapper.toDto(locationList.getContent());
        return new PageResponse<List<LocationDTO>>()
            .success()
            .data(result)
            .dataCount(locationList.getTotalElements());
    }
    public CommonResponse findPackageNeedToBeStored(String storageRequestCode, String locationCode, Integer pageIndex, Integer pageSize){
        Pageable pageable = pageSize == 0
            ? Pageable.unpaged()
            : PageRequest.of(pageIndex, pageSize);
        LocationEntity location = locationRepository.findByLocationCodeIgnoreCaseAndIsActiveTrue(locationCode);
        if (location == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        Page<PackageDTO> page = locationPackageRepository.findPackageByLocationAndStorageRequest(location.getId(), storageRequestCode, pageable);
        return new PageResponse<List<PackageDTO>>()
            .success()
            .data(page.getContent())
            .dataCount(page.getTotalElements());
    }
}
