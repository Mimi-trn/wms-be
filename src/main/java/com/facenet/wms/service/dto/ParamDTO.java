package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ParamDTO {
    private Integer paramId;
    private String paramCode;
    private String paramValue;
    private String paramDesc;
    private Double exchangeRate;

    public Boolean isValid() {
        return this.paramCode != null
            && this.paramValue != null;
    }
}
