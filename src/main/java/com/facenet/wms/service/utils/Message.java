package com.facenet.wms.service.utils;

public final class Message {
    public static final String APS_ERROR = "Có lỗi xảy ra, vui lòng kiểm tra lại hệ thống APS";
    public static final String TECH_FORM_NOT_NULL = "Không được để trống mã phiếu công nghệ";

    public static final String PROFILE_NOT_NULL = "Không được để trống mã profile";

    public interface CONSIGNMENT_CONTRACT {
        String CREATE_SUCCESS = "Thêm mới hợp đồng ký gửi thành công";
        String UPDATE_SUCCESS = "Cập nhật hợp đồng ký gửi thành công";
    }

    public interface PURCHASE_ORDER {
        String CREATE_SUCCESS = "Thêm mới PO thành công";
        String UPDATE_SUCCESS = "Cập nhật PO thành công";
    }

    public interface GDN {
        String CREATE_SUCCESS = "Tạo phiếu xuất kho thành công";
        String PICKUP_COMPLETE = "Lấy hàng thành công";
        String PACKAGE_QUANTITY_EXCEED = "Số lượng kiện xuất không được lớn hơn số lượng kiện hàng hiện có";
    }

    public interface REASON {
        String IMPORT_REQUEST_REFUSE = "Từ chối yêu cầu nhập kho thành công";
        String IMPORT_REQUEST_REVOKE = "Thu hồi yêu cầu nhập kho thành công";
    }

    public interface FILE {
        String NOT_EXISTS = "File không tồn tại";
        String UPLOAD_SUCCESS = "lưu file thành công";
    }

    public interface IMPORT_REQUEST {
        String CREATE_SUCCESS = "Thêm mới yêu cầu nhập kho thành công";
        String CREATE_DRAFT_SUCCESS = "Lưu nháp yêu cầu nhập kho thành công";
        String RESEND_SUCCESS = "Gửi duyệt yêu cầu nhập kho thành công";

    }

    public interface EXPORT_REQUEST {
        String NOT_FOUND = "Không tìm thấy bản ghi";
    }

    public static String STOCK_NOT_ENOUGH (String productCode, String warehouseName, Double quantity){
        return productCode + "trong kho " + warehouseName + " không đáp ứng số lượng yêu cầu. Số lượng tồn hiện tại: " + quantity;
    };

    public interface GRN {
        String CREATE_SUCCESS = "Tạo phiếu nhập kho thành công";
        String NOT_EXIST = "Phiếu không tồn tại";
    }

    public interface IQC {
        String CREATE_SUCCESS = "Tạo yêu cầu IQC thành công";
    }

    public interface WO {
        String PRODUCT_COMPLETE_QUANTITY_UPDATE = "Cập nhật số lượng hoàn thành thành công";
        String PRODUCT_NOT_EXIST = "Thành phẩm không tồn tại";
    }

    public interface QMS {
        String WO_ITEM_LIST_NOT_EXISTS = "";
        String PRODUCT_NOT_EXIST = "Thành phẩm không tồn tại";
    }

    public interface WAREHOUSE {
        String SET_ACTIVE_SUCCESS = "Kho đã hoạt động lại";
    }
}
