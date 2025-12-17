package com.facenet.wms.repository.custom;

import com.facenet.wms.domain.ItemExportEntity;
import com.facenet.wms.service.dto.ItemExportDTO;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ItemExportCustomRepository {
    List<ItemExportDTO> getAllItemProductByExportRequestCode(String exportRequestCode);

    List<ItemExportDTO> getAllItemMaterialByExportRequestCode(String exportRequestCode);

    List<ItemExportDTO> getAllItemOtherByExportRequestCode(String exportRequestCode);

    List<ItemExportDTO> getAllItemByGdnCodeV2(String gdnCode);

    List<ItemExportEntity> getAllItemByGdnCodeQms(String exportRequestCode, String gdnCode);

    Page<StockDTO> findStockExportHistoryByPhysicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable);
    Page<StockDTO> findStockExportHistoryByLogicalWarehouse(PageFilterInput<StockDTO> input, Pageable pageable);


}
