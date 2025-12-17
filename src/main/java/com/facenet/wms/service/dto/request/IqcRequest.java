package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.WmsImportRequestDTO;
import java.util.List;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class IqcRequest {

    private WmsImportRequestDTO importRequestDTO;

    private List<ItemDTO> listItem;

    public Boolean isValid() {
        return listItem.size() > 0 && importRequestDTO.getImportType() != null;
    }
}
