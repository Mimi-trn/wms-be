package com.facenet.wms.service.dto.request;

import com.facenet.wms.service.dto.PurchaseOrderDTO;
import com.facenet.wms.service.dto.PurchaseOrderItemDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderRequest {

    private PurchaseOrderDTO purchaseOrderDTO;

    private List<PurchaseOrderItemDTO> listItem;

    public Boolean isValid() {
        return listItem.size() > 0
            && purchaseOrderDTO.getSource() != null
            && purchaseOrderDTO.getDeliveryAt() != null
            && purchaseOrderDTO.getCurrency() != null
            && purchaseOrderDTO.getExchangeRate() != null
            && purchaseOrderDTO.getExchangeRate() > 0;
    }
}
