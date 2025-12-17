package com.facenet.wms.service.dto.response;

import com.facenet.wms.service.dto.OwtrDTO;
import com.facenet.wms.service.dto.OwtrItemDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OwtrResponse {

    private OwtrDTO owtrDTO;
    private List<OwtrItemDTO> listItems;
}
