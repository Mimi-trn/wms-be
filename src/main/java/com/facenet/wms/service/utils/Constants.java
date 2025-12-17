package com.facenet.wms.service.utils;

import java.util.Map;

public final class Constants {

    public static final String PRODUCTION_WAREHOUSE = "K0001";
    public static final String BROKEN_WAREHOUSE = "K0025";
    public static final int CONTRACT_STATUS_OPEN = 2;
    public static final int CONTRACT_STATUS_CLOSE = 1;
    public static final int GROUP_PRODUCT = 103;
    public static final int IMPORT_TYPE_PURCHASE = 1;
    public static final int IMPORT_TYPE_PRODUCT = 2;
    public static final int IMPORT_TYPE_SURPLUS_MATERIAL = 3;
    public static final int IMPORT_TYPE_CONSIGNMENT = 4;
    public static final int IMPORT_TYPE_FAULT = 5;
    public static final int IMPORT_TYPE_OTHER = 6;
    public static final int EXPORT_TYPE_PRODUCT = 2;
    public static final int EXPORT_TYPE_MATERIAL = 1;
    public static final int EXPORT_TYPE_OTHER = 3;
    public static final String EXPORT_TYPE_MATERIAL_STRING = "Xuất kho sản xuất";
    public static final int EXPORT_REQUEST_STATUS_DRAFT = 0;
    public static final int EXPORT_REQUEST_STATUS_SEND_APPROVE = 1;
    public static final int EXPORT_REQUEST_STATUS_REFUSE = 2;
    public static final int EXPORT_REQUEST_STATUS_EXPORTING = 3;
    public static final int EXPORT_REQUEST_STATUS_DONE = 4;
    public static final int QMS_IMPORT_REQUEST_APPROVE = 1;
    public static final int QMS_IMPORT_REQUEST_REFUSE = 2;
    public static final int GRN_STATUS_DRAFT = 0;
    public static final int GRN_STATUS_UNSIGNED = 1;
    public static final int GRN_STATUS_SIGNED = 2;
    public static final int GRN_IMPORTED = 2;
    public static final int GRN_UNIMPORTED = 1;
    public static final int GDN_UNIMPORTED = 1;
    public static final int GDN_IMPORTED = 2;
    public static final int GDN_STATUS_DRAFT = 0;
    public static final int GDN_STATUS_UNSIGNED = 1;
    public static final int GDN_STATUS_SIGNED = 2;
    public static final int LOCATION_PACKAGE_STATUS_NOT_STORED = 1;
    public static final int LOCATION_PACKAGE_STATUS_STORED = 2;
    public static final int PACKAGE_STATUS_LOCATION_UNASSIGNED = 1;
    public static final int PACKAGE_STATUS_LOCATION_ASSIGNED = 2;
    public static final int FILE_TYPE_REPORT = 2;
    public static final int FILE_TYPE_OTHER = 1;

    public interface REASON {
        Integer TYPE_REFUSE = 1;
        Integer TYPE_REVOKE = 2;
    }

    public interface IMPORT_REQUEST {
        Integer STATUS_DRAFT = 0;
        Integer STATUS_NEW = 5;
        Integer STATUS_WAIT_TO_HANDLE = 6;
        Integer STATUS_HANDLING = 7;
        Integer STATUS_REFUSE_IMPORT = 8;
        Integer STATUS_IMPORTING = 9;
        Integer STATUS_COMPLETE = 10;
    }

    public interface IQC {
        Integer STATUS_DRAFT = 0;
        Integer STATUS_SENT = 1;
        Integer STATUS_REFUSE = 2;
        Integer STATUS_QCING = 3;
    }

    public interface NOTIFICATION {
        String CONTRACT_CREATE = "WMS_CONSIGNMENT_CONTRACT_CREATE";
        String IQC_CREATE = "WMS_IQC_CREATE";
        String IMPORT_REQUEST_CREATE = "WMS_IMPORT_REQUEST_CREATE";
        String IMPORT_REQUEST_REFUSE = "WMS_IMPORT_REQUEST_REFUSE";
        String IQC_QC = "WMS_IQC_QC";
        String GRN_CREATE = "WMS_GRN_CREATE";
        String GDN_CREATE = "WMS_GDN_CREATE";
        String PO_CREATE = "WMS_PO_CREATE";
        String WO_ISSUE = "WMS_WORK_ORDER_ISSUE";
        String EXPORT_REQUEST_CREATE = "WMS_EXPORT_REQUEST_CREATE";
        String EXPORT_REQUEST_REFUSE = "WMS_EXPORT_REQUEST_REFUSE";
        String PICKUP_REQUEST_COMPLETE = "WMS_PICKUP_REQUEST_COMPLETE";
        String STORAGE_REQUEST_HEADING = "Yêu cầu lưu kho mới";
        String PICKUP_REQUEST_HEADING = "Yêu cầu lấy hàng mới";
    }

    public interface FUNCTION {
        String LIST_PO = "Danh sách PO";
        String LIST_CONTRACT_CONSIGNMENT = "Danh sách hợp đồng ký gửi";
        String LIST_SO = "Danh sách SO";
        String LIST_WAREHOUSE = "Danh sách kho";
        String DIRGRAM_WAREHOUSE = "Sơ đồ kho";
        String LIST_ITEM_LOCATION = "Danh sách vị trí hàng hóa";
        String LIST_PRODUCTION = "Danh sách lệnh sản xuất";
        String LIST_REQUIRE_STORAGE = "Danh sách yêu cầu lưu kho";
        String LIST_REQUEST_PICKUP = "Danh sách yêu cầu lấy hàng";
        String CREATE_REQUEST_IQC = "Tạo yêu cầu IQC";
        String HANDLE_IQC_FAILD = "Xử lý đơn hàng IQC thất bại";
        String LIST_REQUEST_IQC = "Danh sách yêu cầu IQC";
        String REQUEST_IMPORT_WAREHOUSE = "Yêu cầu nhập kho";
        String LIST_RECEIPT = "Danh sách phiếu nhập kho";
        String REQUEST_EXPORT_WAREHOUSE = "Yêu cầu xuất kho";
        String LIST_DELIVERY_BILL = "Danh sách phiếu xuất kho";
        String INVENTORY_REQUEST = "Yêu cầu kiểm kê";
        String INVENTORY_DECLERATION = "Khai báo kiểm kê";
        String APPROVAL_INVENTORY_FORM = "Phê duyệt phiếu kiểm kê";
        String LIST_INVENTORY_FORM = "Danh sách phếu kiểm kê";
        String SETTING_ALERT = "Cấu hình cảnh báo";
        String SETTING_EMAIL = "Cấu hình email nhận cảnh báo";
        String IQC_FAIL = "Tạo yêu cầu IQC lại";
    }

    public interface PURCHASE_ORDER {
        Integer STATUS_DRAFT = 0;
        Integer STATUS_CLOSE = 1;
        Integer STATUS_OPEN = 2;
    }

    public interface CONSIGNMENT_CONTRACT {
        Integer STATUS_DRAFT = 0;
        Integer STATUS_CLOSE = 1;
        Integer STATUS_OPEN = 2;
    }

    public interface ITEM {
        Integer STATUS_IS_IQC = 0;
        Integer STATUS_SEND_IQC = 1;
        Integer STATUS_QC_PASS = 2;
        Integer STATUS_QC_FAIL = 3;
        Integer STATUS_IMPORT_DONE = 4;
    }

    public interface WORK_ORDER {
        Integer STATUS_MATERIAL_RECEIVED = 7;
        Integer STATUS_WAIT_IMPORT = 9;
    }

    public interface EXCEL {
        String SHEET_PURCHASE_ORDER = "Purchase order";
        String SHEET_PURCHASE_ORDER_ITEM = "Item";
        String SHEET_STOCK = "Sheet1";
        String CELL_PO_CODE = "mã po";
        String CELL_PR_CODE = "mã pr";
        String CELL_SOURCE = "nguồn";
        String CELL_DOCUMENT_AT = "ngày tài liệu";
        String CELL_DELIVERY_AT = "ngày giao hàng";
        String CELL_STATUS = "trạng thái";
        String CELL_CURRENCY = "đơn vị tiền tệ";
        String CELL_EXCHANGE_RATE_PRICE = "tỷ giá chuyển đổi";
        String CELL_NOTE = "ghi chú";
        String CELL_DISCOUNT = "giảm giá (%)";
        String CELL_TAX = "thuế (%)";
        String CELL_SHIPPING_TYPE = "phương thức vận chuyển";
        String CELL_SHIP_TO = "địa chỉ nhận hàng";
        String CELL_SUPPLIER_ADDRESS = "địa chỉ nhà cung cấp";
        String CELL_PRODUCT_CODE = "mã hàng hóa";
        String CELL_ITEM_NAME = "tên hàng hóa";
        String CELL_DESCRIPTION = "mô tả hàng hóa";
        String CELL_SUPPLIER = "nhà cung cấp";
        String CELL_SUPPLIER_UOM = "đơn vị NCC";
        String CELL_SUPPLIER_QUANTITY = "số lượng NCC";
        String CELL_UOM = "đơn vị tính (uom)";
        String CELL_EXCHANGE_RATE = "tỷ số quy đổi";
        String CELL_SUPPLIER_UNIT_PRICE = "đơn giá ncc";
        String CELL_STOCK_CODE = "mã";
        String CELL_STOCK_NAME = "tên";
        String CELL_STOCK_UOM = "đvt";
        String CELL_STOCK_AMOUNT = "số lượng";
    }

    public interface WAREHOUSE {
        String PRODUCTION = "K0001";
        String NGHN = "HNNG";

        interface STATUS {
            Integer ACTIVE = 1;
            Integer INACTIVE = 0;
        }
    }

    /**
     * Danh sach loại nhập kho
     */
    public static final Map<Integer, String> IMPORT_TYPE = Map.ofEntries(
        Map.entry(IMPORT_TYPE_PURCHASE, "Nhập kho mua hàng"),
        Map.entry(IMPORT_TYPE_PRODUCT, "Nhập kho BTP/TP"),
        Map.entry(IMPORT_TYPE_SURPLUS_MATERIAL, "Nhập kho NVL dư thừa"),
        Map.entry(IMPORT_TYPE_CONSIGNMENT, "Nhập kho hàng ký gửi"),
        Map.entry(IMPORT_TYPE_FAULT, "Nhập kho hàng lỗi"),
        Map.entry(IMPORT_TYPE_OTHER, "Nhập kho khác")
    );

    /**
     * Danh sach loại xuất kho
     */
    public static final Map<Integer, String> EXPORT_TYPE = Map.ofEntries(
        Map.entry(EXPORT_TYPE_MATERIAL, "Xuất kho sản xuất"),
        Map.entry(EXPORT_TYPE_PRODUCT, "Xuất kho thành phẩm"),
        Map.entry(EXPORT_TYPE_OTHER, "Xuất kho khác")
    );

    public interface WTR_STATUS {
        Integer NEW_REQUEST = 1;
        Integer REJECTED = 2;
        Integer TRANSFERRED = 3;
    }

    /**
     * Danh sách mã lỗi
     */
    public interface Code {
        String SUCCESS = "00";
        String Inventory_is_zero = "101";

    }

    private Constants() {}
}
