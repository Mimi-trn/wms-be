package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.IqcRequestDTO;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class QmsIqcRequest {

    private IqcRequestDTO importRequestDTO;

    private List<IqcRequestDTO> itemIqcDTOList;
}
