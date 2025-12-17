package com.facenet.wms.service.dto;

import java.util.List;
import lombok.Data;

@Data
public class WtrNewDTO {

    private WtrDTO wtrDTO;
    private List<ItemTransferDTO> itemTransferDTOList;
}
