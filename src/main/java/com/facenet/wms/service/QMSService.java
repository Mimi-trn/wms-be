package com.facenet.wms.service;

import com.facenet.wms.config.QmsConfigure;
import com.facenet.wms.domain.ExportRequestEntity;
import com.facenet.wms.domain.GdnEntity;
import com.facenet.wms.domain.ImportRequestEntity;
import com.facenet.wms.domain.ItemExportEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.ItemExportCustomRepository;
import com.facenet.wms.repository.custom.PackageCustomRepository;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.RequestIqcAgain;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.ItemExportMapper;
import com.facenet.wms.service.utils.Constants;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class QMSService {

    private final Logger log = LogManager.getLogger(QMSService.class);

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Value("${qms.api.addIqcRequest}")
    private String apiUrlAddIqcRequest;

    @Value("${qms.api.deleteIqcRequest}")
    private String apiUrlDeleteIqcRequest;

    @Value("${qms.api.iqcRequestAgain}")
    private String apiUrlIqcRequestAgain;

    @Value("${qms.api.updateIqcRequestStatus}")
    private String apiUrlUpdateIqcRequestStatus;

    @Value("${qms.api.notiWarehouseImportIQCDone}")
    private String apiUrlNotiWarehouseImportIQCDone;

    @Value("${qms.api.notiWarehouseImportFinalQCDone}")
    private String apiUrlNotiWarehouseImportFinalQCDone;
    private final RestTemplate restTemplate;

    private final QmsConfigure configure;

    @Autowired
    private GdnRepository gdnRepository;

    @Autowired
    private ItemExportCustomRepository itemExportCustomRepository;

    @Autowired
    private ExportItemLocationPackageRepository exportItemLocationPackageRepository;

    @Autowired
    private ItemExportMapper itemExportMapper;

    @Autowired
    private ExportRequestRepository exportRequestRepository;

    @Autowired
    private PackageCustomRepository packageCustomRepository;

    @Autowired
    private ItemExportRepository itemExportRepository;

    public QMSService(RestTemplate restTemplate, QmsConfigure configure) {
        this.restTemplate = restTemplate;
        this.configure = configure;
    }

    public ResponseEntity<?> callApiQmsAddIqcRequest(ImportRequestEntity importRequestEntity, List<ItemDTO> itemDTOList) {
        QmsMksImportRequestDTO qmsMksImportRequestDTO = new QmsMksImportRequestDTO(importRequestEntity);
        List<QmsMksItemsDTO> qmsMksItemsDTOList = new ArrayList<>();
        for (ItemDTO itemDTO:itemDTOList) {
            QmsMksItemsDTO qmsMksItemsDTO = new QmsMksItemsDTO(itemDTO);
            qmsMksItemsDTOList.add(qmsMksItemsDTO);
        }
        qmsMksImportRequestDTO.setItemsDTOList(qmsMksItemsDTOList);
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<QmsMksImportRequestDTO> httpEntity = new HttpEntity<>(qmsMksImportRequestDTO, headers);

        ResponseEntity<Object> response = restTemplate.exchange(
            apiUrlAddIqcRequest,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<Object>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            return ResponseEntity.noContent().build();
        }
        return null;
    }

    public ResponseEntity<?> callApiQmsDeleteIqcRequest(String importRequestCode) {
        String finalApiUrlDeleteIqcRequest = apiUrlDeleteIqcRequest + importRequestCode;
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<IqcRequestDTO> httpEntity = new HttpEntity<>(headers);

        ResponseEntity<Object> response = restTemplate.exchange(
            finalApiUrlDeleteIqcRequest,
            HttpMethod.GET,
            httpEntity,
            new ParameterizedTypeReference<Object>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            return ResponseEntity.noContent().build();
        }
        return null;
    }

    public ResponseEntity<?> callApiQmsIqcRequestAgain(String importRequestCode) {
        String finalApiUrlIqcRequestAgain = apiUrlIqcRequestAgain + importRequestCode;
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<RequestIqcAgain> httpEntity = new HttpEntity<>(headers);

        ResponseEntity<Object> response = restTemplate.exchange(
            finalApiUrlIqcRequestAgain,
            HttpMethod.GET,
            httpEntity,
            new ParameterizedTypeReference<Object>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            return ResponseEntity.noContent().build();
        }
        return null;
    }

    /**
     * Cập nhật trạng thái yêu cầu iqc sau khi tạo phiếu nhập kho (Chỉ mkv dùng)
     * @param updateImportRequestDTO
     * @return
     */
    public ResponseEntity<?> callApiQmsUpdateIqcRequestStatus(UpdateImportRequestDTO updateImportRequestDTO) {
//        System.err.println(updateImportRequestDTO.toString());
//        String accessToken = configure.getAccessToken();
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.setBearerAuth(accessToken);
//
//        HttpEntity<UpdateImportRequestDTO> httpEntity = new HttpEntity<>(updateImportRequestDTO, headers);
//
//        ResponseEntity<Object> response = restTemplate.exchange(
//            apiUrlUpdateIqcRequestStatus,
//            HttpMethod.POST,
//            httpEntity,
//            new ParameterizedTypeReference<>() {}
//        );
//
//        if (response.getStatusCode() == HttpStatus.OK) {
//            return ResponseEntity.noContent().build();
//        }
        return null;
    }

    public ResponseEntity<?> getWoMaterialListExport(String woCode) {
        if (StringUtils.isEmpty(woCode)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "woCode");
        }
        if (gdnRepository.findAllByWoCodeAndIsActiveTrue(woCode).isEmpty()) {
            throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        }
        //Tìm tất cả phiếu xuất có woCode = param truyền vào
        List<GdnEntity> gdnEntityList = gdnRepository.findAllByWoCodeAndIsActiveTrue(woCode);
        List<QmsItemExportDTO> qmsItemExportDTOList = new ArrayList<>();
        //Với mỗi phiếu, query lấy danh sách hàng hóa
        for (GdnEntity gdnEntity:gdnEntityList) {
            ExportRequestEntity exportRequestEntity = exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(gdnEntity.getExportRequestCode());
            List<ItemExportEntity> listItem = itemExportCustomRepository.getAllItemByGdnCodeQms(gdnEntity.getExportRequestCode(), gdnEntity.getGdnCode());
            if (listItem.size() != 0) {
                for (ItemExportEntity itemExportEntity : listItem) {
                    QmsItemExportDTO qmsItemExportDTO = itemExportMapper.toDtoQms(itemExportEntity);
                    qmsItemExportDTO.setGdnCode(gdnEntity.getGdnCode());
                    qmsItemExportDTO.setExportQuantity(
                        exportItemLocationPackageRepository.findTotalExportQuantityByItemAndGdn(
                            itemExportEntity.getId(),
                            gdnEntity.getGdnCode()
                        ));
                    qmsItemExportDTO.setExportType(Constants.EXPORT_TYPE_MATERIAL_STRING);
                    qmsItemExportDTO.setExportRequestCreatedAt(exportRequestEntity.getCreatedAt());
                    qmsItemExportDTO.setGdnCreatedAt(gdnEntity.getCreatedAt());
                    qmsItemExportDTO.setGdnCreatedBy(gdnEntity.getCreatedBy());
                    qmsItemExportDTO.setDeliveryAt(gdnEntity.getDeliveryAt());
                    qmsItemExportDTO.setWoCode(gdnEntity.getWoCode());
                    qmsItemExportDTOList.add(qmsItemExportDTO);
                }
            }
        }
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(qmsItemExportDTOList));
    }

    public ResponseEntity<?> getWoMaterialListExportV2(String woCode) {
        if (StringUtils.isEmpty(woCode)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "woCode");
        }
        if (gdnRepository.findAllByWoCodeAndIsActiveTrue(woCode).isEmpty()) {
            throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        }
        //Tìm tất cả phiếu xuất có woCode = param truyền vào
        List<GdnEntity> gdnEntityList = gdnRepository.findAllByWoCodeAndIsActiveTrue(woCode);
        List<QmsItemExportDTO> qmsItemExportDTOList = new ArrayList<>();
        //Với mỗi phiếu, query lấy danh sách hàng hóa
        for (GdnEntity gdnEntity:gdnEntityList) {
            ExportRequestEntity exportRequestEntity = exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(gdnEntity.getExportRequestCode());
            List<ItemExportEntity> listItem = itemExportRepository.findAllByGdnCode(gdnEntity.getGdnCode());
            if (!listItem.isEmpty()) {
                for (ItemExportEntity itemExportEntity : listItem) {
                    QmsItemExportDTO qmsItemExportDTO = itemExportMapper.toDtoQms(itemExportEntity);
                    qmsItemExportDTO.setExportRequestCode(gdnEntity.getExportRequestCode());
                    qmsItemExportDTO.setGdnCode(gdnEntity.getGdnCode());
                    qmsItemExportDTO.setProductCode(itemExportEntity.getItemCode());
                    qmsItemExportDTO.setExportQuantity(itemExportEntity.getActualQuantity());
                    qmsItemExportDTO.setExportType(Constants.EXPORT_TYPE_MATERIAL_STRING);
                    if (exportRequestEntity == null) {
                        qmsItemExportDTO.setExportRequestCreatedAt(null);
                    }
                    else {
                        qmsItemExportDTO.setExportRequestCreatedAt(exportRequestEntity.getCreatedAt());
                    }
                    qmsItemExportDTO.setGdnCreatedAt(gdnEntity.getCreatedAt());
                    qmsItemExportDTO.setGdnCreatedBy(gdnEntity.getCreatedBy());
                    qmsItemExportDTO.setDeliveryAt(gdnEntity.getDeliveryAt());
                    qmsItemExportDTO.setWoCode(gdnEntity.getWoCode());
                    qmsItemExportDTOList.add(qmsItemExportDTO);
                }
            }
        }
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(qmsItemExportDTOList));
    }

    /**
     * Trả về số lượng thực nhập của hàng hóa (chỉ hàng tốt)
     * @param woCode
     * @return danh sách hàng hóa kèm số lượng thực nhập của nó
     */
    public ResponseEntity<?> getWoProductListImportByWoCode(String woCode) {
        if (StringUtils.isEmpty(woCode)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "woCode");
        }
        //TODO query tất cả kiện thuộc GRN có woCode = param và import type = 2
        // Group lại theo mã hàng hóa
        List<QmsMksItemsDTO> itemsDTOList = packageCustomRepository.getTotalProductImportQuantityByWoCodeQms(woCode);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(itemsDTOList));
    }

    public ResponseEntity<?> notiWarehouseImportIQCDone(String importRequestCode){
        String urlNotiWarehouseImportIQCDone = apiUrlNotiWarehouseImportIQCDone +"/"+ importRequestCode;
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(headers);
        try{
            ResponseEntity<Object> response = restTemplate.exchange(
                urlNotiWarehouseImportIQCDone,
                HttpMethod.POST,
                httpEntity,
                new ParameterizedTypeReference<Object>() {}
            );
            return response;
        }
        catch (Exception e){
            return ResponseEntity
                .status(HttpStatus.EXPECTATION_FAILED)
                .body("500 Error");
        }
    }

    public ResponseEntity<?> notiWarehouseImportfinalQCDone(String importRequestCode){
        String urlNotiWarehouseImportFinalQCDone = apiUrlNotiWarehouseImportFinalQCDone + "/" + importRequestCode;
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(headers);
        try{
            ResponseEntity<Object> response = restTemplate.exchange(
                urlNotiWarehouseImportFinalQCDone,
                HttpMethod.POST,
                httpEntity,
                new ParameterizedTypeReference<Object>() {}
            );
            return response;
        }
        catch (Exception e){
            return ResponseEntity
                .status(HttpStatus.EXPECTATION_FAILED)
                .body(e.getMessage());
        }
    }
}
