package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.GrnDTO;
import com.facenet.wms.service.dto.ItemDTO;
import java.util.List;
import lombok.*;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrnRequest {

    private GrnDTO grnDTO;

    private List<ItemDTO> listItem;

    public Boolean isValid() {
        return listItem.size() > 0 && grnDTO.getImportType() != null && grnDTO.getImportRequestCode() != null ;
    }
}
