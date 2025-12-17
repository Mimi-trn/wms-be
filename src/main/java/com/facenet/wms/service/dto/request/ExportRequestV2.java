package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.ExportRequestDTO;
import com.facenet.wms.service.dto.ItemExportDTO;
import java.util.List;
import lombok.*;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExportRequestV2 {

    private ExportRequestDTO exportRequestDTO;

    private List<ItemExportDTO> listItem;

    public Boolean isValid() {
        return listItem.size() > 0 && exportRequestDTO.getExportType() != null;
    }
}
