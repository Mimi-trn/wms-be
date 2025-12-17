package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.service.dto.ApsMksItemsDTO;
import com.facenet.wms.service.dto.ItemDTO;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface ItemCustomRepository {
    Page<ItemDTO> findItemForQrCode(PageFilterInput<ItemDTO> input, Pageable pageable);

    Page<ItemEntity> findItemForContract(PageFilterInput<ItemDTO> input, Pageable pageable);

    Page<StockDTO> findStockImportHistoryByLogicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable);
    Page<ItemDTO> getItemForInventory(PageFilterInput<ItemDTO> input, Pageable pageable);

    Page<StockDTO> findStockImportHistoryByPhysicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable);
    Page<StockDTO> findAllStockProductCode(PageFilterInput<StockDTO> filterInput, Pageable pageable);

    List<ApsMksItemsDTO> getFinalQcQuantity(List<String> productCodeList);
}
