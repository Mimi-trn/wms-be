package com.facenet.wms.service;

import com.facenet.wms.domain.StockHistoryEntity;
import com.facenet.wms.repository.StockHistoryRepository;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.service.dto.StockDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.mapper.StockHistoryMapper;
import com.facenet.wms.service.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class StockHistoryService {
    private static final Logger logger = LoggerFactory.getLogger(StockHistoryService.class);

    @Autowired
    StockHistoryRepository stockHistoryRepository;

    @Autowired
    StockHistoryMapper stockHistoryMapper;

    @Autowired
    private StockCustomRepositorty stockCustomRepositorty;

    /**
     * Tiến trình lưu tồn kho theo ngày
     * Cứ đầu giờ sáng hôm sau, tiến trình chạy lưu lại tồn hôm trước
     */
    @Scheduled(cron="0 1 0 * * ?", zone="Asia/Ho_Chi_Minh")
    public void saveStockHistory() {
        PageFilterInput<StockDTO> filterInput = new PageFilterInput<>();
        filterInput.setPageIndex(0);
        filterInput.setPageSize(0);
        filterInput.setFilter(new StockDTO());
        List<StockDTO> stockDTOList = stockCustomRepositorty.getStockByLogicalWarehouse(filterInput, filterInput.getPageable()).getContent();
        List<StockHistoryEntity> stockHistoryEntityList = stockHistoryMapper.toEntity(stockDTOList);
        stockHistoryEntityList.stream().forEach(foo -> foo.setStockDate(Instant.now().minus(1, ChronoUnit.DAYS)));
        stockHistoryRepository.saveAll(stockHistoryEntityList);
    }

    public List<StockDTO> getStockHistory(Instant stockDate) {
        String stockDateString = Utils.convertToddMMyyyy(stockDate);
        List<StockHistoryEntity> entityList;
        if (stockDate != null) {
            entityList = stockHistoryRepository.findByStockDateAndIsActiveTrue(Utils.startOfDay(stockDate));
        } else {
            entityList = stockHistoryRepository.findByIsActiveTrue();
        }
        if (!entityList.isEmpty()) {
            return stockHistoryMapper.toDto(entityList);
        }
        return null;
    }
}
