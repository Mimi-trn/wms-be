package com.facenet.wms.service;

import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.domain.LocationItemEntity;
import com.facenet.wms.repository.LocationItemRepository;
import com.facenet.wms.repository.LocationRepository;
import com.facenet.wms.service.dto.MappedItemDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;


@Service
public class LocationItemService
{
    private final Logger log = LoggerFactory.getLogger(LocationItemService.class);
    private final LocationItemRepository locationItemRepository;
    private final EntityManager entityManager;
    private final LocationRepository locationRepository;

    public LocationItemService(LocationItemRepository locationItemRepository, EntityManager entityManager, LocationRepository locationRepository) {
        this.locationItemRepository = locationItemRepository;
        this.entityManager = entityManager;
        this.locationRepository = locationRepository;
    }

    public void mapLocationWithItem(String locationCode, String itemCode)
    {
        if(locationItemRepository.existsByLocationCodeAndItemCode(locationCode, itemCode)) {
            throw new CustomException(HttpStatus.CONFLICT, itemCode + " đã được map với " + locationCode);
        }
        LocationItemEntity locationItemEntity = new LocationItemEntity();
        locationItemEntity.setLocationCode(locationCode);
        locationItemEntity.setItemCode(itemCode);
        locationItemRepository.save(locationItemEntity);
    }

    @Transactional
    public PageResponse<List<MappedItemDTO>> getListMappedItem(PageFilterInput<MappedItemDTO> input, Pageable pageable, String locationCode)
    {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT ")
            .append("   co.product_code, co.pro_name, co.note, lo_it.id ")
            .append("FROM wms_link_location_item lo_it ")
            .append("LEFT JOIN wms_location lo ON lo_it.location_code = lo.location_code ")
            .append("LEFT JOIN coitt co ON lo_it.item_code = co.product_code ")
            .append("WHERE lo.location_code = ?1 ")
        ;

        int paramIndex = 2;

        if(input.getFilter().getItemCode() != null && !input.getFilter().getItemCode().isEmpty()) {
            sql.append(" AND LOWER(it.product_code) LIKE LOWER(?" + paramIndex + ") ");
            paramIndex++;
        }
        if(input.getFilter().getItemName() != null && !input.getFilter().getItemName().isEmpty()) {
            sql.append(" AND LOWER(it.item_name) LIKE LOWER(?" + paramIndex + ") ");
            paramIndex++;
        }
        if(input.getFilter().getNote() != null && !input.getFilter().getNote().isEmpty()) {
            sql.append(" AND LOWER(it.note) LIKE LOWER(?" + paramIndex + ") ");
            paramIndex++;
        }

        paramIndex = 2;
        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter(1, locationCode);

        if (input.getFilter().getItemCode() != null && !input.getFilter().getItemCode().isEmpty()) {
            query.setParameter(paramIndex++, "%" + input.getFilter().getItemCode() + "%");
        }
        if (input.getFilter().getItemName() != null && !input.getFilter().getItemName().isEmpty()) {
            query.setParameter(paramIndex++, "%" + input.getFilter().getItemName() + "%");
        }
        if (input.getFilter().getNote() != null && !input.getFilter().getNote().isEmpty()) {
            query.setParameter(paramIndex++, "%" + input.getFilter().getNote() + "%");
        }

        // Retrieve and map results
        List<Object[]> results;
        int totalRows = query.getResultList().size(); // Count the total rows
        if (pageable.isPaged()) {
            results = query.setFirstResult((int) pageable.getOffset()).setMaxResults(pageable.getPageSize()).getResultList();
        } else {
            results = query.getResultList(); // No pagination
        }
        List<MappedItemDTO> reportList = new ArrayList<>();

        for (Object[] result : results) {
            MappedItemDTO dto = new MappedItemDTO();

            dto.setItemCode((String) result[0]);
            dto.setItemName((String) result[1]);
            dto.setNote((String) result[2]);
            dto.setId((Integer) result[3]);

            reportList.add(dto);
        }

        return new PageResponse<List<MappedItemDTO>>()
            .errorCode("00")
            .message("Thành công")
            .isOk(true)
            .dataCount(totalRows)
            .data(reportList);
    }

    public void deleteMappedItem(Integer mappedItemId)
    {
        LocationItemEntity locationItemEntity = locationItemRepository.findById(mappedItemId).orElseThrow(
            () -> new CustomException(HttpStatus.NOT_FOUND, "Không tìm thấy hàng hóa đã map")
        );
        locationItemRepository.delete(locationItemEntity);
    }

    public ResponseEntity<CommonResponse<?>> importExcelData(String locationCode, MultipartFile file)
    {
        try {
            InputStream inputStream = file.getInputStream();
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            // Form excel contain ItemID, ItemCode, ItemName, Note
            List<LocationItemEntity> locationItemList = new ArrayList<>();
            for (int i = 1; i <= sheet.getLastRowNum(); i++)
            {
                Row row = sheet.getRow(i);
                if(locationItemRepository.existsByLocationCodeAndItemCode(locationCode, row.getCell(0).getStringCellValue())) {
                    return ResponseEntity.badRequest().body(new CommonResponse<>().message(row.getCell(0).getStringCellValue() + " đã được map với " + locationCode));
                }
                LocationItemEntity locationItemEntity = new LocationItemEntity();
                locationItemEntity.setLocationCode(locationCode);
                locationItemEntity.setItemCode(row.getCell(0).getStringCellValue());
                locationItemList.add(locationItemEntity);
            }
            locationItemRepository.saveAll(locationItemList);
            workbook.close();
            return ResponseEntity.ok().body(new CommonResponse<>().message("Import success"));
        } catch (IOException ignored) {
            return ResponseEntity.badRequest().body(new CommonResponse<>().message("Error processing file: " + ignored.getMessage()));
        }
    }

    public List<LocationByProductCodeResponse> getLocationByProductCode(String productCode)
    {
        List<LocationItemEntity> locationItemList = locationItemRepository.findByItemCode(productCode);
        List<LocationByProductCodeResponse> locationByProductCodeResponseList = new ArrayList<>();
        for (LocationItemEntity locationItem : locationItemList)
        {
            LocationEntity location = locationRepository.findByLocationCodeIgnoreCaseAndIsActiveTrue(locationItem.getLocationCode());
            LocationByProductCodeResponse locationByProductCodeResponse = new LocationByProductCodeResponse();
            locationByProductCodeResponse.setId(location.getId());
            locationByProductCodeResponse.setLocationCode(location.getLocationCode());
            locationByProductCodeResponse.setLocationName(location.getLocationName());
            locationByProductCodeResponseList.add(locationByProductCodeResponse);
        }
        return locationByProductCodeResponseList;
    }


    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class LocationByProductCodeResponse
    {
        Integer locationId;
        String locationCode;
        String locationName;

        public LocationByProductCodeResponse(Integer id, String locationCode, String locationName) {
            this.locationId = id;
            this.locationCode = locationCode;
            this.locationName = locationName;
        }

        public LocationByProductCodeResponse() {}

        public String getLocationCode() {
            return locationCode;
        }

        public void setLocationCode(String locationCode) {
            this.locationCode = locationCode;
        }

        public String getLocationName() {
            return locationName;
        }

        public void setLocationName(String locationName) {
            this.locationName = locationName;
        }

        public Integer getId() {
            return locationId;
        }

        public void setId(Integer id) {
            this.locationId = id;
        }
    }
}
