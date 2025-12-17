package com.facenet.wms.service.dto.excel;

import com.facenet.wms.domain.PurchaseOrderEntity;
import com.facenet.wms.domain.PurchaseOrderItemEntity;

import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderExcel {
    private List<PurchaseOrderEntity> listPurchaseOrder = new ArrayList<>();

    private List<PurchaseOrderItemEntity> listItem = new ArrayList<>();

    public List<PurchaseOrderItemEntity> getListItem() {
        return listItem;
    }

    public void setListItem(List<PurchaseOrderItemEntity> listItem) {
        this.listItem = listItem;
    }

    public List<PurchaseOrderEntity> getListPurchaseOrder() {
        return listPurchaseOrder;
    }

    public void setListPurchaseOrder(List<PurchaseOrderEntity> listPurchaseOrder) {
        this.listPurchaseOrder = listPurchaseOrder;
    }
}
