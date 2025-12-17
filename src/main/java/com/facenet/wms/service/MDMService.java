package com.facenet.wms.service;

import com.facenet.wms.config.MdmConfigure;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class MDMService {

    private final Logger log = LogManager.getLogger(MDMService.class);

    @Autowired
    private StockCustomRepositorty stockCustomRepositorty;

    @Value("${mdm.api.customer}")
    private String apiUrlCustomer;

    @Value("${mdm.api.product}")
    private String apiUrlProduct;

    @Value("${mdm.api.user}")
    private String apiUrlUser;

    @Value("${mdm.api.vendorParam}")
    private String apiUrlVendorParam;

    @Value("${mdm.api.employee}")
    private String apiUrlEmployee;

    @Value("${mdm.api.itemInfo}")
    private String apiUrlItemInfo;

    private final RestTemplate restTemplate;

    private final MdmConfigure configure;

    public MDMService(RestTemplate restTemplate, MdmConfigure configure) {
        this.restTemplate = restTemplate;
        this.configure = configure;
    }

    public ResponseEntity<PageResponse<List<CustomerDTO>>> callApiMdmCustomer(PageFilterInput2<CustomerDTO> input) {
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        input.setCommon("");
        HttpEntity<PageFilterInput2<CustomerDTO>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<PageResponse<List<CustomerDTO>>> response = restTemplate.exchange(
            apiUrlCustomer,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<PageResponse<List<CustomerDTO>>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            PageResponse<List<CustomerDTO>> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    public ResponseEntity<PageResponse<List<CoittDTO>>> callApiMdmProduct(PageFilterInput<CoittDTO> input) {
        log.info("PageSize: {}", input.getPageSize());

        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput<CoittDTO>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<PageResponse<List<CoittDTO>>> response = restTemplate.exchange(
            apiUrlProduct,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<PageResponse<List<CoittDTO>>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            PageResponse<List<CoittDTO>> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    public ResponseEntity<PageResponse<List<UserRepresentation>>> callApiMdmUser(PageFilterInput2<AdminUserMdmDTO> input) {
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput2<AdminUserMdmDTO>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<PageResponse<List<UserRepresentation>>> response = restTemplate.exchange(
            apiUrlUser,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<PageResponse<List<UserRepresentation>>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            PageResponse<List<UserRepresentation>> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    public String getEmailByUsername(String username) {
        AdminUserMdmDTO adminUserMdmDTO = new AdminUserMdmDTO();
        adminUserMdmDTO.setUsername(username);
        PageFilterInput2 pageFilterInput2 = new PageFilterInput2();
        pageFilterInput2.setPageNumber(0);
        pageFilterInput2.setPageSize(10);
        pageFilterInput2.setFilter(adminUserMdmDTO);
        ResponseEntity<PageResponse<List<UserRepresentation>>> response = callApiMdmUser(pageFilterInput2);
        return response.getBody().getData().get(0).getEmail();
    }

    public ResponseEntity<?> getStockListByProductCode(PageFilterInput<StockDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());
        Page<StockDTO> list = stockCustomRepositorty.getStockListByProductCode(filterInput, pageable);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockDTO>>(list.getTotalElements()).success().data(list.getContent()));
    }

    public ResponseEntity<PageResponse<List<VendorDTO>>> callApiMdmVendor(String productCode, PageFilterInput2<VendorDTO> input) {
        String finalApiUrlVendorParam = apiUrlVendorParam + productCode;
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput2<VendorDTO>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<PageResponse<List<VendorDTO>>> response = restTemplate.exchange(
            finalApiUrlVendorParam,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<PageResponse<List<VendorDTO>>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            PageResponse<List<VendorDTO>> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    public ResponseEntity<PageResponse<List<EmployeeDTOV2>>> callApiEmployee(PageFilterInput2<EmployeeDTOV2> input) {
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<PageFilterInput2<EmployeeDTOV2>> httpEntity = new HttpEntity<>(input, headers);

        ResponseEntity<PageResponse<List<EmployeeDTOV2>>> response = restTemplate.exchange(
            apiUrlEmployee,
            HttpMethod.POST,
            httpEntity,
            new ParameterizedTypeReference<PageResponse<List<EmployeeDTOV2>>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            PageResponse<List<EmployeeDTOV2>> pageResponse = response.getBody();
            if (pageResponse != null) {
                return response;
            } else {
                return ResponseEntity.noContent().build();
            }
        }
        return null;
    }

    public CoittDTO callApiGetItemInfo(String itemCode) {
        String finalItemInfo = apiUrlItemInfo + itemCode;
        String accessToken = configure.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        HttpEntity<?> httpEntity = new HttpEntity<>(headers);
        ResponseEntity<CoittDTO> response = restTemplate.exchange(
            finalItemInfo,
            HttpMethod.GET,
            httpEntity,
            new ParameterizedTypeReference<CoittDTO>() {}
        );
        if (response.getStatusCode().equals(HttpStatus.OK)) {
            return response.getBody();
        } else {
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "Có lỗi xảy ra");
        }
    }
}
