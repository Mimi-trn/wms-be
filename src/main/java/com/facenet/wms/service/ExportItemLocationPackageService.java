package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.dto.ExportItemLocationPackageDTO;
import com.facenet.wms.service.dto.ItemExportDTO;
import com.facenet.wms.service.mapper.ExportItemLocationPackageMapper;
import com.facenet.wms.service.mapper.ItemExportMapper;
import com.facenet.wms.service.mapper.WoMaterialExportMapper;
import com.facenet.wms.service.mapper.WoProductExportMapper;
import com.facenet.wms.service.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ExportItemLocationPackageService {

    private final Logger log = LoggerFactory.getLogger(ExportItemLocationPackageService.class);

    @Autowired
    private ItemExportRepository itemExportRepository;

    @Autowired
    private ExportRequestRepository exportRequestRepository;

    @Autowired
    private ItemExportMapper itemExportMapper;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockService stockService;

    @Autowired
    private WoMaterialExportService woMaterialExportService;

    @Autowired
    private WoProductExportService woProductExportService;

    @Autowired
    private ExportItemLocationPackageRepository exportItemLocationPackageRepository;

    @Autowired
    private PackageService packageService;

    @Autowired
    private ExportItemLocationPackageMapper exportItemLocationPackageMapper;

    @Autowired
    private LocationPackageRepository locationPackageRepository;

    @Autowired
    private WoProductExportRepository woProductExportRepository;

    @Autowired
    private WoMaterialExportRepository woMaterialExportRepository;

    @Autowired
    private WoProductExportMapper woProductExportMapper;

    @Autowired
    private WoMaterialExportMapper woMaterialExportMapper;

    @Autowired
    private WebSocketService webSocketService;

    public void deleteItemsByExportCodeNotInList(String exportCode, List<ItemExportDTO> itemList) {
        List<ItemExportEntity> itemEntityList = itemExportRepository.findAllByExportRequestCodeAndIsActiveTrue(exportCode);
        if (itemEntityList == null) {
            log.trace("No item to delete");
        } else {
            for (ItemExportEntity item : itemEntityList) {
                if (itemList.stream().noneMatch(p -> p.getId() != null && p.getId().equals(item.getId()))) {
                    item.setRequestQuantity(null);
                    item.setExportRequestCode(null);
                    item.setNote(null);
                }
            }
            itemExportRepository.saveAll(itemEntityList);
            log.trace("delete items success");
        }
    }

    public void deleteItemsByGdnNotInListV2(Integer exportItemId, String gdnCode, List<ExportItemLocationPackageDTO> exportPackageList) {
        List<ExportItemLocationPackageEntity> packageList =
            exportItemLocationPackageRepository.findAllByExportItemIdAndGdnCodeAndIsActiveTrue(
                exportItemId, gdnCode);
        if (packageList == null) {
            log.trace("No item to delete");
        } else {
            for (ExportItemLocationPackageEntity item : packageList) {
                if (exportPackageList.stream().noneMatch(p -> p.getId() != null && p.getId().equals(item.getId()))) {
                    item.setIsActive(false);
                }
            }
            exportItemLocationPackageRepository.saveAll(packageList);
            log.trace("delete items success");
        }
    }

    /**
     *
     * @param gdnEntity
     * @param exportPackageList
     */
    //TODO: Cập nhật số lượng tồn
    // Cập nhật số lượng cần xuất kho (material only)
    public void updateItemsQuantityAfterApprovedGdnV3(GdnEntity gdnEntity, List<ExportItemLocationPackageEntity> exportPackageList) {
        for (ExportItemLocationPackageEntity exportPackage: exportPackageList) {
            exportPackage.setPickupQuantity(0);
            if (gdnEntity.getExportType() == Constants.EXPORT_TYPE_MATERIAL) {
                stockService.updateStockAfterApproveGdnMaterialV3(gdnEntity, exportPackage);
            } else {
                stockService.updateStockAfterApproveGdnV3(gdnEntity, exportPackage);
            }
            packageService.updateQuantityAfterAprroveGdn(exportPackage);
        }
        exportItemLocationPackageRepository.saveAll(exportPackageList);
    }

    public void updateItemUnexportQuantityAfterApproveGdn(ExportItemLocationPackageEntity exportPackage) {
        ItemExportEntity itemExportEntity = itemExportRepository.findByIdAndIsActiveTrue(exportPackage.getExportItemId());
        WoMaterialExportEntity materialExportEntity = woMaterialExportRepository.findByIdAndIsActiveTrue(itemExportEntity.getMaterialId());
        Double quantity = locationPackageRepository.findQuantityPerPackageByLocationPackage(exportPackage.getLocationPackageId());
        Double itemQuantityInPackage = exportPackage.getExportPackageQuantity() * quantity;
        itemExportEntity.setUnexportedQuantity(itemExportEntity.getUnexportedQuantity() - itemQuantityInPackage);
        materialExportEntity.setUnexportedQuantity(materialExportEntity.getUnexportedQuantity() - itemQuantityInPackage);
        itemExportRepository.save(itemExportEntity);
        woMaterialExportRepository.save(materialExportEntity);
    }
}
