package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.ExportItemLocationPackageDTO;
import com.facenet.wms.service.dto.GdnDTO;
import io.micrometer.common.util.StringUtils;
import lombok.*;

import java.util.List;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GdnRequestV2 {
    private GdnDTO gdnDTO;

    private List<ExportItemLocationPackageDTO> listItem;

    private String exportType;

    public Boolean isValid() {
        return listItem.size() > 0 && !StringUtils.isEmpty(gdnDTO.getExportRequestCode());
    }
}
