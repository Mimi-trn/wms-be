package com.facenet.wms.service.dto;

import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class GrnPrintConfigDTO {
    private Integer id;
    private String company_name;
    private String company_address;
    private String company_logo;
    private Integer is_active;

}
