package com.facenet.wms.service.dto.response;

import com.facenet.wms.service.dto.ItemExportDTO;
import com.facenet.wms.service.dto.GdnDTO;
import lombok.*;

import java.util.List;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GdnResponseV2 {
    private GdnDTO gdnDTO;

    private List<ItemExportDTO> itemList;

}
