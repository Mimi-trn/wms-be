package com.facenet.wms.service;

import com.facenet.wms.config.ApsConfigure;
import com.facenet.wms.domain.ExportItemLocationPackageEntity;
import com.facenet.wms.domain.ExportRequestEntity;
import com.facenet.wms.domain.GdnEntity;
import com.facenet.wms.domain.LocationPackageEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.ApsSellOrderDTO;
import com.facenet.wms.service.dto.ApsSellOrderProductDto;
import com.facenet.wms.service.dto.ApsWorkOrderDto;
import com.facenet.wms.service.dto.ExportPackageApsDTO;
import com.facenet.wms.service.dto.request.GdnAPSRequest;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.mapper.GdnMapper;
import com.facenet.wms.service.utils.Constants;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class APSService {

    private final Logger log = LogManager.getLogger(APSService.class);

    @Value("${aps.api.wo}")
    private String apiUrlWo;

    @Value("${aps.api.approveDnl}")
    private String apiUrlApproveDnl;

    @Value("${aps.api.sell-order}")
    private String apiUrlSellOrder;

    @Value("${aps.api.sell-order-list-order-product}")
    private String apiUrlSellOrderProduct;

    @Value("${aps.api.update-work-order-status}")
    private String apiUrlUpdateWorkOrderStatus;

    @Value("${aps.api.update-work-order-export-status}")
    private String apiUrlUpdateWorkOrderExportStatus;

    @Value("${aps.api.update-work-order-export-status-v2}")
    private String apiUrlUpdateWorkOrderExportStatusV2;

    @Value("${aps.api.update-wo-importing}")
    private String apiUrlWoImporting;

    @Value("${aps.api.importedWo}")
    private String apiUrlImportedWo;
    private final RestTemplate restTemplate;

    private final ApsConfigure configure;

    @Autowired
    private GdnMapper gdnMapper;
    @Autowired
    private GdnRepository gdnRepository;
    @Autowired
    private LocationPackageRepository locationPackageRepository;
    @Autowired
    private ItemExportRepository itemExportRepository;
    @Autowired
    private ExportRequestRepository exportRequestRepository;
    @Autowired
    private ExportItemLocationPackageRepository exportItemLocationPackageRepository;

    public APSService(RestTemplate restTemplate, ApsConfigure configure) {
        this.restTemplate = restTemplate;
        this.configure = configure;
    }

    public ResponseEntity<CommonResponse<?>> callApiApsWo(PageFilterInput2<ApsWorkOrderDto> input) {
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput2<ApsWorkOrderDto>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<CommonResponse<?>> response = restTemplate.exchange(
            apiUrlWo,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<CommonResponse<?>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            CommonResponse<?> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    /**
     * Duyệt dnl cho APS-MKV
     * @param gdnCode
     * @return
     */
    public ResponseEntity<Boolean> callApiApsApproveDnl(String gdnCode) {
        String finalApiUrlApproveDnl = apiUrlApproveDnl + gdnCode;
        System.err.println("***********************" + finalApiUrlApproveDnl);
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput2<ApsWorkOrderDto>> httpEntity = new HttpEntity<>(headers);

        ResponseEntity<Boolean> response = restTemplate.exchange(
            finalApiUrlApproveDnl,
            HttpMethod.PUT,
            httpEntity,
            new ParameterizedTypeReference<Boolean>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            Boolean pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }
    public ResponseEntity<PageResponse<List<ApsSellOrderDTO>>> callApiApsSellOrder(PageFilterInput2<ApsSellOrderDTO> input) {
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput2<ApsSellOrderDTO>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<PageResponse<List<ApsSellOrderDTO>>> response = restTemplate.exchange(
            apiUrlSellOrder,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<PageResponse<List<ApsSellOrderDTO>>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            PageResponse<List<ApsSellOrderDTO>> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }
    public ResponseEntity<CommonResponse<?>> callApiApsSellOrderProduct(PageFilterInput2<ApsSellOrderProductDto> input) {
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput2<ApsSellOrderProductDto>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<CommonResponse<?>> response = restTemplate.exchange(
            apiUrlSellOrderProduct,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<CommonResponse<?>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            CommonResponse<?> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    public ResponseEntity<CommonResponse> callApiApsUpdateWorkOrderStatus(String woCode, Integer status) {
        String finalApiUrlUpdateWorkOrderStatus = apiUrlUpdateWorkOrderStatus + woCode;
        ApsWorkOrderDto apsWorkOrderDto = new ApsWorkOrderDto();
        apsWorkOrderDto.setStatus(status);
        System.err.println("***********************" + finalApiUrlUpdateWorkOrderStatus);
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<?> httpEntity = new HttpEntity<>(apsWorkOrderDto, headers);

        ResponseEntity<CommonResponse> response = restTemplate.exchange(
            finalApiUrlUpdateWorkOrderStatus,
            HttpMethod.PUT,
            httpEntity,
            new ParameterizedTypeReference<CommonResponse>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            CommonResponse result = response.getBody();
            if (result != null) {
                return ResponseEntity.status(HttpStatus.OK).body(result);
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    /**
     * Tạo phiếu nhập kho từ aps mkv
     * Lưu thông tin phiếu
     * Từ productCode, locationId truyền vào, tìm tất cả package có mã hàng hóa và vị trí tương ứng
     * Tạo bản ghi nối package và export_item
     * @param textInput
     * @return
     */
    @Transactional
    public ResponseEntity<?> createGdnAps(GdnAPSRequest textInput) {
        if (!textInput.isValid()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Item list, export type, warehouse code cannot be empty"));
        }
        if (StringUtils.isEmpty(textInput.getGdnDTO().getExportRequestCode())) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400","export request code can not be empty", false));
        }
        if (textInput.getListItem().size() == 0) {
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().result("400","must insert at list 1 item", false));
        }
        GdnEntity gdnEntity;
        gdnEntity = gdnMapper.toEntity(textInput.getGdnDTO());
        gdnEntity.setGdnCode(
            "PX" +
                String.format(
                    "%07d",
                    (gdnRepository.count() > 0 ? gdnRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                )
        );
        Integer itemExportId;
        List<LocationPackageEntity> locationPackageEntities = new ArrayList<>();
        List<ExportItemLocationPackageEntity> exportPackageList = new ArrayList<>();
        /**
         * Lướt qua danh sách vị trí hàng hóa đầu vào
         * Lấy ra tất cả kiện có mã hàng hóa và vị trí khớp với giá trị truyền vào
         * Với mỗi kiện, tạo một bản ghi map giữa kiện và hàng yêu cầu xuất
         */
        for (ExportPackageApsDTO exportPackageApsDTO:textInput.getListItem()) {
            itemExportId = itemExportRepository.getIdByProductCodeAndExportRequestCode(exportPackageApsDTO.getProductCode(), gdnEntity.getExportRequestCode());
            for (LocationPackageEntity locationPackage : locationPackageEntities) {
                exportPackageList.add(
                    new ExportItemLocationPackageEntity(
                        itemExportId,
                        gdnEntity.getGdnCode(),
                        locationPackage.getId(),
                        locationPackage.getPackageQuantity()
                    ));
            }
        }
        ExportRequestEntity exportRequestEntity =
            exportRequestRepository.findByExportRequestCodeAndIsActiveTrue(gdnEntity.getExportRequestCode());
        //Sau khi gửi duyệt phiếu, trạng thái yêu cầu chuyển thành "đang xuất kho"
        exportRequestEntity.setStatus(Constants.EXPORT_REQUEST_STATUS_EXPORTING);
        //Sau khi gửi duyêt, phiếu ở trạng thái chờ duyệt
        gdnEntity.setStatus(Constants.GDN_UNIMPORTED);
        gdnEntity.setExportAt(Instant.now());
        exportItemLocationPackageRepository.saveAll(exportPackageList);
        exportRequestRepository.save(exportRequestEntity);
        gdnRepository.save(gdnEntity);
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(gdnEntity.getGdnCode()));
    }

    public ResponseEntity<CommonResponse> callApiApsUpdateWorkOrderExportStatus(String woCode, Boolean status) {
        log.info("start callApiApsUpdateWorkOrderExportStatus");
        String finalApiUrlUpdateWorkOrderExportStatus = apiUrlUpdateWorkOrderExportStatus + woCode + "&isExportCompleted=" + status;
        System.err.println("***********************" + finalApiUrlUpdateWorkOrderExportStatus);
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        HttpEntity<?> httpEntity = new HttpEntity<>(headers);
        ResponseEntity<CommonResponse> response = restTemplate.exchange(
            finalApiUrlUpdateWorkOrderExportStatus,
            HttpMethod.GET,
            httpEntity,
            new ParameterizedTypeReference<CommonResponse>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            CommonResponse result = response.getBody();
            if (result != null) {
                return ResponseEntity.status(HttpStatus.OK).body(result);
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    public ResponseEntity<CommonResponse> callApiApsUpdateWorkOrderExportStatusV2(String woCode, Boolean status) {
        log.info("!!! start callApiApsUpdateWorkOrderExportStatusV2 with woCode={}", woCode);

        String finalApiUrlUpdateWorkOrderExportStatus = apiUrlUpdateWorkOrderExportStatusV2
            + woCode + "&isExportCompleted=" + status;

        String accessToken = configure.getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        HttpEntity<?> httpEntity = new HttpEntity<>(headers);

        try {
            log.info("!!! [WMS] Gọi API APS tại URL: {}", finalApiUrlUpdateWorkOrderExportStatus);

            ResponseEntity<CommonResponse> response = restTemplate.exchange(
                finalApiUrlUpdateWorkOrderExportStatus,
                HttpMethod.GET,
                httpEntity,
                new ParameterizedTypeReference<CommonResponse>() {}
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                CommonResponse result = response.getBody();
                if (result != null) {
                    log.info("!!! [WMS] API APS trả về thành công");
                    return ResponseEntity.status(HttpStatus.OK).body(result);
                } else {
                    log.warn("!!! [WMS] API APS trả về không có nội dung");
                    return ResponseEntity.noContent().build();
                }
            } else {
                log.error("!!! [WMS] API APS trả về lỗi trạng thái: {}", response.getStatusCode());
                return ResponseEntity.status(response.getStatusCode()).build();
            }

        } catch (ResourceAccessException e) {
            log.error("!!! [WMS] Lỗi kết nối hoặc timeout khi gọi API APS: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).build();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("!!! [WMS] Lỗi HTTP khi gọi API APS: statusCode={}, message={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (Exception e) {
            log.error("!!! [WMS] Lỗi không xác định khi gọi API APS: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Chuyển wo chờ nhập kho
     */
    public CommonResponse updateWoImporting(String woCode, String productCode){
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        String api = apiUrlWoImporting+"?woCode="+ woCode+"&productCode="+productCode;
        log.info("!!! WMS call APS với URL: " + api);
        HttpEntity<String> httpEntity = new HttpEntity<>( headers);
        try{
            ResponseEntity<CommonResponse> response = restTemplate.exchange(api, HttpMethod.POST, httpEntity, new ParameterizedTypeReference<CommonResponse>() {});
            return response.getBody();
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Hoàn thành wo chuyển trạng thái đã nhập kho
     */
    public CommonResponse finishWorkOrder(String woCode, String productCode){
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        String api = apiUrlImportedWo+"?woCode="+ woCode+"&productCode="+productCode;
        log.info("!!! WMS call APS với URL: " + api);
        HttpEntity<String> httpEntity = new HttpEntity<>( headers);
        try{
            ResponseEntity<CommonResponse> response = restTemplate.exchange(api, HttpMethod.POST, httpEntity, new ParameterizedTypeReference<CommonResponse>() {});
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

}
