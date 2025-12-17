package com.facenet.wms.service.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WarningConfigurationInfoDTO {
    public Boolean emailWarning;
    public Boolean systemWarning;
    public Boolean inventoryWarning;
    public Boolean expirationWarning;
    public Boolean soonExpirationWarning;
    public Boolean lessThanMinQuantityInventoryWarning;
    public Boolean lessThanDefiniteQuantityInventoryWarning;
    public Double warningQuantity;
    public Integer duration;
    public Integer durationType;
}
