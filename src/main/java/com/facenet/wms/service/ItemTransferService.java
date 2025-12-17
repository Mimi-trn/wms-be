package com.facenet.wms.service;

import com.facenet.wms.repository.ItemTransferRepository;
import com.facenet.wms.service.dto.ItemTransferDTO;
import com.facenet.wms.service.mapper.ItemTransferMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItemTransferService {

    private final ItemTransferRepository itemTransferRepository;

    private final ItemTransferMapper itemTransferMapper;

    public void createListItemTransfer(String transferRequestCode, List<ItemTransferDTO> items) {
        for (ItemTransferDTO item : items) {
            item.setTransferRequestCode(transferRequestCode);
            item.setOpenQuantity(item.getRequestQuantity());
            item.setTransferedQuantity(0.0);
            item.setIsActive(true);
        }
        itemTransferRepository.saveAll(itemTransferMapper.toEntity(items));
    }
}
