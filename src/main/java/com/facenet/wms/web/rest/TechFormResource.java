package com.facenet.wms.web.rest;

import com.facenet.wms.service.WoService;
import com.facenet.wms.service.dto.BomBodyCardMaterialDTO;
import com.facenet.wms.service.dto.ProductionRequirementsDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "api/tech-form")
public class TechFormResource {
    @Autowired
    WoService woService;

    @PreAuthorize("hasAnyAuthority('wms_techform_view', 'FCIM_ADMIN')")
    @PostMapping("/production-requirement")
    public CommonResponse getProductionRequirement(@RequestBody PageFilterInput<ProductionRequirementsDTO> input){
        return woService.getAllProductionRequirement(input);
    }
    @PreAuthorize("hasAnyAuthority('wms_techform_view', 'FCIM_ADMIN')")
    @PostMapping("/bom-body-card-material")
    public CommonResponse getBomBodyCardMaterial(@RequestBody PageFilterInput<BomBodyCardMaterialDTO> input){
        return woService.getAllBomBodyCardMaterial(input);
    }
}
