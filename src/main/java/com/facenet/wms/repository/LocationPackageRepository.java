package com.facenet.wms.repository;

import com.facenet.wms.domain.LocationPackageEntity;
import com.facenet.wms.repository.custom.LocationPackageCustomRepository;
import com.facenet.wms.service.dto.LocationPackageDTO;
import com.facenet.wms.service.dto.PackageDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationPackageRepository extends JpaRepository<LocationPackageEntity, String>, LocationPackageCustomRepository {

    @Query(value = "select new com.facenet.wms.service.dto.LocationPackageDTO(lp.id, lp.locationId, lp.packageId, lp.packageQuantity, (lp.packageQuantity - lp.packageHoldQuantity), p.itemQuantity, CAST((lp.packageQuantity - lp.packageHoldQuantity)  * p.itemQuantity as DOUBLE)) " +
        "from LocationPackageEntity lp " +
        "left join PackageEntity p on lp.packageId = p.id " +
        "left join LocationEntity l on lp.locationId = l.id " +
        "where l.id = :locationId " +
        "and p.isActive = true " +
        "and l.isActive = true " +
        "and (lp.packageQuantity - lp.packageHoldQuantity) > 0 " +
        "and exists (select 1 from ItemEntity i where i.id = p.itemId and i.productCode = :productCode)" )
    List<LocationPackageDTO> findAllLocationPackageForExport(@Param("locationId") Integer locationId,
                                                             @Param("productCode") String productCode);

    LocationPackageEntity findById(Integer id);

    LocationPackageEntity findByLocationIdAndPackageId(Integer locationId, Integer packageId);

    @Query(value = "select p.itemQuantity " +
        "from PackageEntity p " +
        "where p.id = " +
        "(select lp.packageId from LocationPackageEntity lp where lp.id = :locationPackageId)")
    Double findQuantityPerPackageByLocationPackage(@Param("locationPackageId") Integer locationPackageId);

    @Query("select new com.facenet.wms.service.dto.PackageDTO(p.id, p.itemId, i.productCode, p.grnCode, i.itemName, i.description, i.uom, p.itemQuantity, l.packageQuantity, l.putawayQuantity, p.status) from LocationPackageEntity l join PackageEntity p on l.packageId = p.id join ItemEntity i on p.itemId = i.id where l.locationId = ?1 and p.grnCode = ?2")
    Page<PackageDTO> findPackageByLocationAndStorageRequest(Integer locationId, String storageRequestCode, Pageable pageable);

    @Query("select exists (select 1 from LocationPackageEntity lp " +
        "where lp.putawayQuantity < lp.packageQuantity " +
        "and exists (select 1 from PackageEntity p " +
                    "where p.id = lp.packageId " +
                    "and p.grnCode = :grnCode))")
    Boolean isLocationPackageNotPutawayExists(@Param("grnCode") String grnCode);

    @Query("select lp from LocationPackageEntity lp where exists (select 1 from PackageEntity p where p.id = lp.packageId and p.grnCode = :grnCode and p.isActive = true)")
    List<LocationPackageEntity> findAllByGrnCode(@Param("grnCode") String grnCode);
}
