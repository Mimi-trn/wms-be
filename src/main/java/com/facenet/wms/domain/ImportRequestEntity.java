package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "wms_import_request")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ImportRequestEntity extends AbstractAuditingEntity<Integer> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "import_request_id")
    private Integer id;

    @Column(name = "import_request_code")
    private String importRequestCode;

    @Column(name = "import_type")
    private Integer importType;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "wo_code")
    private String woCode;

    @Column(name = "start_at")
    private Instant startAt;

    @Column(name = "end_at")
    private Instant endAt;

    @Column(name = "po_code")
    private String poCode;

    @Column(name = "note")
    private String note;

    @Column(name = "invoice_code")
    private String invoiceCode;

    @Column(name = "shipper")
    private String shipper;

    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "consignment_contract_code")
    private String consignmentContractCode;

    @Column(name = "return_receipt_code")
    private String returnReceiptCode;

    @Column(name = "so_code")
    private String soCode;

    @Column(name = "customer_code")
    private String customerCode;

    @Column(name = "number_of_warehouse")
    private Integer numberOfWarehouse = 1;

    @Column(name = "iqc_request_code")
    private String iqcRequestCode;

    @Column(name = "iqc_status")
    private Integer iqcStatus;

    @Column(name = "total_lot_number")
    private Integer totalLotNumber;

    @Column(name = "delivery_at")
    private Instant deliveryAt;

    @Column(name = "request_expiration_date")
    private Instant requestExpirationDate;

    @Column(name = "sell_order_product")
    private String sellOrderProduct;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "requester")
    private String requester;

    @Column(name = "requester_name")
    private String requesterName;

    @Column(name = "doc_entry")
    private Integer docEntry;

    @Column(name = "doc_num")
    private Integer lineNum;

    @Column(name = "doc_status")
    private String docStatus;

    @Column(name = "import_type_id")
    private String importTypeId;

    @Column(name = "doc_date")
    private Instant docDate;

    @Column(name = "vendor_code")
    private String vendorCode;

    @Column(name = "vendor_name")
    private String vendorName;

    @Column(name = "bpl_name")
    private String bplName;

    // constructor for import request purchase (yêu cầu nhập kho mua hàng)
    public ImportRequestEntity(
        String importRequestCode,
        Integer importType,
        String poCode,
        String note,
        String invoiceCode,
        String shipper,
        String warehouseCode
    ) {
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        this.poCode = poCode;
        this.note = note;
        this.invoiceCode = invoiceCode;
        this.shipper = shipper;
        this.warehouseCode = warehouseCode;
    }

    // constructor for import request production (yêu cầu nhập kho sản xuất)
    //                 import request left over material (yêu cầu nhập kho NVL dư thừa)
    public ImportRequestEntity(
        String importRequestCode,
        Integer importType,
        String woCode,
        String note,
        String shipper,
        String warehouseCode
    ) {
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        this.woCode = woCode;
        this.note = note;
        this.shipper = shipper;
        this.warehouseCode = warehouseCode;
    }

    // constructor for import request consignment goods (yêu cầu nhập kho hàng ký gửi)
    //                 import request returned goods (yêu cầu nhập kho hàng bán bị trả lại)
    public ImportRequestEntity(
        String importRequestCode,
        Integer importType,
        String note,
        String shipper,
        String warehouseCode,
        String consignmentContractCode,
        String customerCode,
        String returnReceiptCode
    ) {
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        this.note = note;
        this.shipper = shipper;
        this.warehouseCode = warehouseCode;
        this.consignmentContractCode = consignmentContractCode;
        this.customerCode = customerCode;
        this.returnReceiptCode = returnReceiptCode;
    }

    // constructor for import request exception (yêu cầu nhập kho khác)
    public ImportRequestEntity(String importRequestCode, Integer importType, String note, Integer status) {
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        this.note = note;
        this.status = status;
    }
    // constructor for import request surplus materials(nhập kho nvl dư thừa sau sản xuất)
    public ImportRequestEntity(String importRequestCode, Integer importType, Integer status, String woCode, String note, String shipper, String warehouseCode) {
        this.importRequestCode = importRequestCode;
        this.importType = importType;
        this.status = status;
        this.woCode = woCode;
        this.note = note;
        this.shipper = shipper;
        this.warehouseCode = warehouseCode;
    }

    @Override
    public Integer getId() {
        return this.id;
    }
}
