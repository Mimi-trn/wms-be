package com.facenet.wms.enums;

public enum NotificationEnum {
    WMS_GROUP_ADMIN("Admin"),
    FCIM_ADMIN("Admin"),
    WMS_GROUP_QCER("Bộ phận QC"),
    WMS_GROUP_SALER("Bộ phận bán hàng"),
    WMS_GROUP_BUYER("Bộ phận mua hàng"),
    WMS_GROUP_KEEPER("Bộ phận thủ kho"),
    WMS_GROUP_WAREHOUSE_STAFF("Bộ phận nhân viên kho"),
    WMS_PO_CREATE("PO mới:"),
    WMS_CONSIGNMENT_CONTRACT_CREATE("Hợp đồng ký gửi mới:"),
    WMS_IQC_CREATE("Yêu cầu IQC mới:"),
    WMS_IQC_QC("Cập nhật yêu cầu IQC:"),
    WMS_IMPORT_REQUEST_CREATE("Yêu cầu nhập kho mới:"),
    WMS_IMPORT_REQUEST_REFUSE_PO("Từ chối yêu cầu nhập kho:"),
    WMS_IMPORT_REQUEST_REFUSE_CONSIGNMENT("Từ chối yêu cầu nhập kho:"),
    WMS_IMPORT_REQUEST_REFUSE_OTHER("Từ chối yêu cầu nhập kho:"),
    WMS_IMPORT_REQUEST_REFUSE_PRODUCT("Từ chối yêu cầu nhập kho:"),
    WMS_IMPORT_REQUEST_REFUSE_RETURN("Từ chối yêu cầu nhập kho:"),
    WMS_IMPORT_REQUEST_REFUSE_SURPLUS("Từ chối yêu cầu nhập kho:"),
    WMS_WORK_ORDER_ISSUE("Lệnh sản xuất mới:"),
    WMS_GRN_CREATE_PO("Phiếu nhập kho mới:"),
    WMS_GRN_CREATE_PRODUCTION("Phiếu nhập kho mới:"),
    WMS_GRN_CREATE_CONSIGNMENT("Phiếu nhập kho mới:"),
    WMS_GRN_CREATE_RETURN("Phiếu nhập kho mới:"),
    WMS_GRN_CREATE_SURPLUS("Phiếu nhập kho mới:"),
    WMS_GRN_CREATE_OTHER("Phiếu nhập kho mới:"),
    WMS_EXPORT_REQUEST_CREATE("Yêu cầu xuất kho mới:"),
    WMS_EXPORT_REQUEST_REFUSE_MATERIAL("Từ chối yêu cầu xuất kho:"),
    WMS_EXPORT_REQUEST_REFUSE_PRODUCT("Từ chối yêu cầu xuất kho:"),
    WMS_EXPORT_REQUEST_REFUSE_OTHER("Từ chối yêu cầu xuất kho:"),
    WMS_GDN_CREATE_MATERIAL("Phiếu xuất kho mới:"),
    WMS_GDN_CREATE_PRODUCT("Phiếu xuất kho mới:"),
    WMS_GDN_CREATE_OTHER("Phiếu xuất kho mới:"),
    WMS_PICKUP_REQUEST_COMPLETE("Hoàn thành yêu cầu lấy hàng:");


    private String id;

    NotificationEnum(String value) {
        this.id = value;
    }

    public String getId() {
        return id;
    }

}
