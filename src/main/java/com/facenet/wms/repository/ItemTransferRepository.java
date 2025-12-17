package com.facenet.wms.repository;

import com.facenet.wms.domain.ItemTransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemTransferRepository extends JpaRepository<ItemTransferEntity, Integer> {
    ItemTransferEntity findByTransferRequestCodeAndItemCode(String transferRequestCode, String itemCode);

    List<ItemTransferEntity> findByTransferRequestCode(String transferRequestCode);
}
