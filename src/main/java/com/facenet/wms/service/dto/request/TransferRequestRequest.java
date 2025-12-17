package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.ItemTransferDTO;
import com.facenet.wms.service.dto.TransferRequestDTO;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferRequestRequest {

    private TransferRequestDTO transferRequestDTO;

    private List<ItemTransferDTO> items;

    public boolean isValid() {
        return (
            !items.isEmpty() &&
            transferRequestDTO.getFromWarehouseCode() != null &&
            transferRequestDTO.getToWarehouseCode() != null &&
            transferRequestDTO.getSender() != null &&
            transferRequestDTO.getReceiver() != null &&
            transferRequestDTO.getTransferDate() != null &&
            transferRequestDTO.getReceivedDate() != null
        );
    }
}
