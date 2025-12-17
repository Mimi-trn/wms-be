package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.WoMaterialExportDTO;
import com.facenet.wms.service.dto.WoProductExportDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExportItemListRequest {
    private List<WoProductExportDTO> productList;
    private List<WoMaterialExportDTO> materialList;
}
