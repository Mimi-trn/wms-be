package com.facenet.wms.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public abstract class GrnDTOResponse {
    private String grnCode;
    private String importRequestCode;
    private Integer importType;
    private String warehouse;
    private Integer status;
    private String note;
}
