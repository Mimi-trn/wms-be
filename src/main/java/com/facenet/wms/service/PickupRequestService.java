package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.GrnCustomRepository;
import com.facenet.wms.repository.custom.PackageCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.GrnEntityMapper;
import com.facenet.wms.service.mapper.ItemMapper;
import com.facenet.wms.service.mapper.LocationMapper;
import com.facenet.wms.service.mapper.PackageMapper;
import com.facenet.wms.service.utils.Constants;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PickupRequestService {

    private static final Logger logger = LoggerFactory.getLogger(PickupRequestService.class);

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
    @Autowired
    ExportItemLocationPackageRepository exportItemLocationPackageRepository;
    @Autowired
    GdnRepository gdnRepository;

    public PickupRequestService() {}

    public CommonResponse findLocationToPickup(String gdnCode, Integer pageIndex, Integer pageSize){
        Pageable pageable = pageSize == 0
            ? Pageable.unpaged()
            : PageRequest.of(pageIndex, pageSize);

        Page<LocationEntity> locationList = exportItemLocationPackageRepository.findLocationToPickupItem(gdnCode, pageable);
        List<LocationDTO> result = locationMapper.toDto(locationList.getContent());
        return new PageResponse<List<LocationDTO>>()
            .success()
            .data(result)
            .dataCount(locationList.getTotalElements());
    }
    public CommonResponse findPackageNeedToPickup(String gdnCode, String locationCode, Integer pageIndex, Integer pageSize){
        Pageable pageable = pageSize == 0
            ? Pageable.unpaged()
            : PageRequest.of(pageIndex, pageSize);
        LocationEntity location = locationRepository.findByLocationCodeIgnoreCaseAndIsActiveTrue(locationCode);
        if (location == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        Page<ExportItemLocationPackageDTO> page = exportItemLocationPackageRepository.getExportItemLocationPackageForPickup(null, gdnCode, locationCode, pageable);
        return new PageResponse<List<ExportItemLocationPackageDTO>>()
            .success()
            .data(page.getContent())
            .dataCount(page.getTotalElements());
    }
    public CommonResponse getGdnListMobileV1(PageFilterInput<GdnMobileV1DTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<GdnMobileV1DTO> result = grnCustomRepository.getGdnListMobileV1(filterInput, pageable);
        return new PageResponse<List<GdnMobileV1DTO>>(result.getTotalElements()).success().data(result.getContent());
    }
    public CommonResponse getPickupRequestDetail(String code, Integer pageIndex, Integer pageSize) {
        Pageable pageable = pageSize == 0
            ? Pageable.unpaged()
            : PageRequest.of(pageIndex, pageSize);
        if (StringUtils.isEmpty(code)) {
            return new CommonResponse<>()
                        .result("400", "Vui lòng nhập đầy đủ thông tin", false);
        }
        GdnMobileV1DTO gdnMobileV1DTO = grnCustomRepository.getGdnDetailMobileV1(code);
        Page<ExportItemLocationPackageDTO> page = exportItemLocationPackageRepository.getExportItemLocationPackageForPickup(null, code, null, pageable);
        gdnMobileV1DTO.setExportItemLocationPackageDTOList(page.getContent());
        gdnMobileV1DTO.setExportItemLocationPackageDTOListCount(page.getTotalElements());
        return new CommonResponse<>().success().data(gdnMobileV1DTO);
    }

    public CommonResponse pickupPackage(List<ExportItemLocationPackageDTO> dtoList) {
        ExportItemLocationPackageEntity exportItemLocationPackageEntity;
        Integer newPickupQuantity;
        for (ExportItemLocationPackageDTO exportItemLocationPackageDTO: dtoList) {
            if (exportItemLocationPackageDTO.getGdnCode() == null ||
                exportItemLocationPackageDTO.getLocationPackageId() == null) {
                return new CommonResponse<>().result(
                        "400",
                        "Vui lòng nhập đầy đủ thông tin",
                        false);
            }
            exportItemLocationPackageEntity = exportItemLocationPackageRepository.findByExportItemIdAndLocationPackageId(
                exportItemLocationPackageDTO.getExportItemId(),
                exportItemLocationPackageDTO.getLocationPackageId());
            newPickupQuantity = exportItemLocationPackageEntity.getPickupQuantity() + exportItemLocationPackageDTO.getPickupQuantity();
            if (newPickupQuantity > exportItemLocationPackageEntity.getExportPackageQuantity()) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "invalid.quantity", "pickup quantity");
            }
            exportItemLocationPackageEntity.setPickupQuantity(newPickupQuantity);
            exportItemLocationPackageRepository.save(exportItemLocationPackageEntity);
        }
        List<ExportItemLocationPackageEntity> list = exportItemLocationPackageRepository.findAllByGdnCodeAndUnfinished(dtoList.get(0).getGdnCode());
        if (list == null || list.isEmpty() ) {
            GdnEntity gdnEntity = gdnRepository.findByGdnCodeAndIsActiveTrue(dtoList.get(0).getGdnCode());
            System.err.println(gdnEntity.getId());
            gdnEntity.setExportStatus(Constants.GDN_STATUS_SIGNED);
            gdnRepository.save(gdnEntity);
        }
        return new CommonResponse<>().success("Lấy hàng thành công");
    }
}
