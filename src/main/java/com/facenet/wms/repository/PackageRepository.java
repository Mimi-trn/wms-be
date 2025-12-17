package com.facenet.wms.repository;

import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.domain.PackageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface PackageRepository extends JpaRepository<PackageEntity, Integer> {
    PackageEntity findByIdAndIsActiveTrue(Integer id);

    Boolean existsByItemIdAndItemQuantityAndIsActiveTrue(Integer itemId, Double itemQuantity);

    @Query("select l from PackageEntity p join LocationPackageEntity lp on p.id = lp.packageId join LocationEntity l on l.id = lp.locationId where p.grnCode = ?1")
    Page<LocationEntity> findLocationCodeByStorageRequestCode(String storageRequestCode, Pageable pageable);
}
