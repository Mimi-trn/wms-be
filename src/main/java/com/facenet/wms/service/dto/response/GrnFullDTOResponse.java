package com.facenet.wms.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrnFullDTOResponse extends GrnDTOResponse{
    private String poCode;
    private String invoiceCode;
    private String woCode;
    private String consignmentContractCode;
    private String customerCode;
    private String returnReportCode;
    private String soCode;
    private String shipper;

    public GrnFullDTOResponse(String grnCode, String importRequestCode, Integer importType, String warehouse, Integer status, String note, String poCode, String invoiceCode, String woCode, String consignmentContractCode, String customerCode, String returnReportCode, String soCode, String shipper) {
        super(grnCode, importRequestCode, importType, warehouse, status, note);
        this.poCode = poCode;
        this.invoiceCode = invoiceCode;
        this.woCode = woCode;
        this.consignmentContractCode = consignmentContractCode;
        this.customerCode = customerCode;
        this.returnReportCode = returnReportCode;
        this.soCode = soCode;
        this.shipper = shipper;
    }
}
