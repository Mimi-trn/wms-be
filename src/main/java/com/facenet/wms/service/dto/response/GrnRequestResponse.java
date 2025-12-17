package com.facenet.wms.service.dto.response;

import com.facenet.wms.service.dto.ItemDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrnRequestResponse {

    private GrnDTOResponse grnDTOResponse;

    private List<ItemDTO> listItem;

    public Boolean isValid() {
        return listItem.size() > 0
            && grnDTOResponse.getImportRequestCode() != null
            && grnDTOResponse.getImportType() != null
            && grnDTOResponse.getWarehouse() != null
            && grnDTOResponse.getStatus() != null;
//            && grnDTO.() != null
//            && grnDTO.getExchangeRate() != null
//            && grnDTO.getShippingType() != null
//            && grnDTO.getShipTo() != null
//            && grnDTO.getSupplierAddress() != null;
    }
}
