package com.facenet.wms.repository;

import com.facenet.wms.domain.LocationEntity;
import com.facenet.wms.repository.custom.LocationCustomRepository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends JpaRepository<LocationEntity, Integer>, LocationCustomRepository {
    List<LocationEntity> findAllByParentAndIsActiveTrue(Integer parent);
    Boolean existsAllByLocationNameIgnoreCaseAndIsActiveTrue(String locationName);

    List<LocationEntity> findAllByStoreIdAndIsActiveTrue(Integer locationWarehouseId);

    @Query(
        "select l from LocationEntity l " +
        "where l.storeId = :locationId " +
        "and exists " +
        "(select 1 from LocationPackageEntity lp " +
        "where lp.locationId = l.id " +
        "and exists (select 1 from PackageEntity p " +
        "where p.id = lp.packageId " +
        "and exists (select 1 from ItemEntity i " +
        "where i.id = p.itemId " +
        "and i.productCode = :productCode)" +
        "and p.isActive = true )" +
        ")" +
        "and l.isActive = true"
    )
    List<LocationEntity> findAllLocationHaveProduct(@Param("productCode") String productCode, @Param("locationId") Integer locationId);

    List<LocationEntity> findByWarehouseCode(String warehouseCode);

    LocationEntity findByLocationCodeIgnoreCaseAndIsActiveTrue(String locationCode);

    LocationEntity findByLocationCodeAndIsActiveTrue(String locationCode);

    Boolean existsAllByLocationNameAndWarehouseCode(String locationName, String warehouseCode);
}
