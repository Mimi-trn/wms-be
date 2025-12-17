package com.facenet.wms.service.dto;

import com.facenet.wms.domain.ImportRequestEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateImportRequestDTO {
    private String importRequestCode;
    private String productCode;
    private String woCode;
    private Integer status;
    private String reason;

    public UpdateImportRequestDTO (ImportRequestEntity importRequestEntity, String productCode, Integer status) {
        this.importRequestCode = importRequestEntity.getImportRequestCode();
        this.productCode = productCode;
        this.woCode = importRequestEntity.getWoCode();
        this.status = status;
    }
}
