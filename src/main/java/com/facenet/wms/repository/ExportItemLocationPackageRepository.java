package com.facenet.wms.repository;

import com.facenet.wms.domain.ExportItemLocationPackageEntity;
import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.repository.custom.ExportItemLocationPackageCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface ExportItemLocationPackageRepository extends JpaRepository<ExportItemLocationPackageEntity, Integer>, ExportItemLocationPackageCustomRepository {
    List<ExportItemLocationPackageEntity> findAllByExportItemIdAndGdnCodeAndIsActiveTrue(Integer exportItemId, String gdnCode);

    List<ExportItemLocationPackageEntity> findAllByGdnCodeAndIsActiveTrue(String gdnCode);

    ExportItemLocationPackageEntity findByIdAndIsActiveTrue(Integer id);

    ExportItemLocationPackageEntity findByExportItemIdAndLocationPackageId(Integer exportItemId, Integer locationPackageId);

    @Query(value = "select sum(ep.exportPackageQuantity * p.itemQuantity) " +
        "from ExportItemLocationPackageEntity ep " +
        "join LocationPackageEntity lp " +
        "on ep.locationPackageId = lp.id " +
        "join PackageEntity p " +
        "on lp.packageId = p.id " +
        "where ep.exportItemId = :exportItemId " +
        "and ep.gdnCode = :gdnCode " +
        "and ep.isActive = true " +
        "group by ep.exportItemId, ep.gdnCode")
    Double findTotalExportQuantityByItemAndGdn(@Param("exportItemId") Integer exportItemId,
                                               @Param("gdnCode") String gdnCode);

    @Query("select distinct l from ExportItemLocationPackageEntity e join LocationPackageEntity lp on e.locationPackageId = lp.id join LocationEntity l on l.id = lp.locationId")
    Page<LocationEntity> findLocationToPickupItem(String gdnCode, Pageable pageable);

    @Query("select ei from ExportItemLocationPackageEntity ei where ei.gdnCode = ?1 and  ei.pickupQuantity < ei.exportPackageQuantity")
    List<ExportItemLocationPackageEntity> findAllByGdnCodeAndUnfinished(String gdnCode);
}
