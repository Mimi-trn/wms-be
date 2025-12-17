package com.facenet.wms.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

@Entity
@Table(name = "wms_items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemEntity extends AbstractAuditingEntity<Integer> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "grn_code")
    private String grnCode;

    @Column(name = "so_code")
    private String soCode;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "description")
    private String description;

    @Column(name = "item_type")
    private String itemType;

    @Column(name = "supplier")
    private String supplier;

    @Column(name = "supplier_name")
    private String supplierName;

    @Column(name = "supplier_uom")
    private String supplierUom;

    @Column(name = "uom")
    private String uom;

    @Column(name = "exchange_rate")
    private Double exchangeRate;

    @Column(name = "supplier_quantity")
    private Double supplierQuantity;

    @Column(name = "open_quantity")
    private Double openQuantity;

    @Column(name = "request_quantity")
    private Double requestQuantity;

    @Column(name = "supplier_unit_price")
    private Double supplierUnitPrice;

    @Column(name = "discount")
    private Double discount;

    @Column(name = "amount")
    private Double amount;

    @Column(name = "actual_quantity")
    private Double actualQuantity;

    @Column(name = "number_of_qc")
    private Integer numberOfQc = 1;

    @Column(name = "iqc_code")
    private String iqcCode;

    @Column(name = "iqc_status")
    private Integer iqcStatus = 1;

    @Column(name = "note")
    private String note;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "po_quantity")
    private Double poQuantity;

    @Column(name = "item_group_id")
    private Integer itemGroupId;

    @Column(name = "remain_quantity")
    private Double remainQuantity = 0D;

    @Column(name = "expired_date")
    private Instant expiredDate;

    @Column(name = "import_date")
    private Instant importDate;

    @Column(name = "import_request_code")
    private String importRequestCode;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "quantity_in_contract")
    private Double quantityInContract;

    @Column(name = "consignment_contract_code")
    private String consignmentContractCode;

    @Column(name = "inventory_request_code")
    private String inventoryRequestCode;

    @Column(name = "inventory_form_code")
    private String inventoryFormCode;

    @Column(name = "inventory_quantity")
    private Double inventoryQuantity;

    @Column(name = "inventory_status")
    private Integer inventoryStatus;

    @Column(name = "difference_quantity")
    private Double differenceQuantity;

    @Column(name = "wo_code")
    private String woCode;

    @Column(name = "part_number")
    private String partNumber; //partNumber cho aps mkv

    @Column(name = "lot_number")
    private String lotNumber;

    @Column(name = "product_id")
    private Integer productId;

    @Column(name = "tax")
    private Integer tax;

    @Column(name = "po_item_id")
    private Integer poItemId;

    @Column(name = "qc_quantity")
    private Double qcQuantity;

    @Column(name = "doc_entry")
    private Integer docEntry;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Column(name = "warehouse_code")
    private String warehouseCode;

    @Column(name = "audit_quantity")
    @Comment("Số lượng kiểm kê thực tế")
    private  Double auditQuantity;

    @Column(name = "conclusion")
    private String conclusion;

    @Column(name ="vendor_code")
    private String vendorCode;

    @Override
    public Integer getId() {
        return this.id;
    }
}
