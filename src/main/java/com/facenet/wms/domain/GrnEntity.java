package com.facenet.wms.domain;

import jakarta.persistence.*;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_grn")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrnEntity extends AbstractAuditingEntity<Integer> {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Basic
    @Column(name = "grn_code")
    private String grnCode;

    @Basic
    @Column(name = "import_request_code")
    private String importRequestCode;

    @Basic
    @Column(name = "import_type")
    private Integer importType;

    @Basic
    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Basic
    @Column(name = "po_code")
    private String poCode;

    @Basic
    @Column(name = "wo_code")
    private String woCode;

    @Basic
    @Column(name = "consignment_contract_code")
    private String consignmentContractCode;

    @Basic
    @Column(name = "customer_code")
    private String customerCode;

    @Basic
    @Column(name = "return_receipt_code")
    private String returnReceiptCode;

    @Basic
    @Column(name = "status")
    private Integer status;

    @Basic
    @Column(name = "shipper")
    private String shipper;

    @Basic
    @Column(name = "note")
    private String note;

    @Basic
    @Column(name = "delivery_at")
    private Instant deliveryAt;

    @Basic
    @Column(name = "import_at")
    private Instant importAt;

    @Basic
    @Column(name = "approver_name")
    private String approverName;

    @Basic
    @Column(name = "approver_code")
    private String approverCode;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;
    @Basic
    @Column(name = "inventory_form_code")
    private String inventoryFormCode;

    @Basic
    @Column(name = "import_status")
    private Integer importStatus;

    @Basic
    @Column(name = "so_code")
    private String soCode;

    @Basic
    @Column(name = "product_code")
    private String productCode;

    @Basic
    @Column(name = "product_name")
    private String productName;

    @Basic
    @Column(name = "customer_name")
    private String customerName;

    @Basic
    @Column(name = "customer_address")
    private String customerAddress;

    @Basic
    @Column(name = "customer_phone")
    private String customerPhone;

    @Basic
    @Column(name = "is_PO")
    private Boolean isPO;/**/

    @Basic
    @Column(name = "import_type_id")
    private String importTypeId;

    @Basic
    @Column(name = "vendor_code")
    private String vendorCode;

    @Basic
    @Column(name = "vendor_name")
    private String vendorName;

    @Basic
    @Column(name = "bpl_name")
    private String bplName;

    @Basic
    @Column(name = "post_date")
    private Instant postDate;

    @Basic
    @Column(name = "doc_date")
    private Instant docDate;

}
