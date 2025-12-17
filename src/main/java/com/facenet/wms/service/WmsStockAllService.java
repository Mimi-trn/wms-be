package com.facenet.wms.service;

import com.facenet.wms.domain.QWmsStockAllEntity;
import com.facenet.wms.domain.WmsStockAllEntity;
import com.facenet.wms.repository.WmsStockAllRepository;
import com.facenet.wms.service.dto.QWmsStockAllDTO;
import com.facenet.wms.service.dto.WmsStockAllDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;


@Service
public class WmsStockAllService {

    @Autowired
    private WmsStockAllRepository wmsStockAllRepository;

    @Autowired
    private EntityManager entityManager;

    /**
     * danh sách tồn kho của nvl
     */
    @Transactional
    public CommonResponse<Page<WmsStockAllDTO>> getAll(PageFilterInput<WmsStockAllDTO> input){
        QWmsStockAllEntity q = QWmsStockAllEntity.wmsStockAllEntity;
        int pageNumber = input.getPageNumber();
        int pageSize = input.getPageSize();

        BooleanBuilder builder = new BooleanBuilder();

        // search common
        if (input.getCommon() != null && !input.getCommon().isBlank()) {
            String common = input.getCommon().toLowerCase();
            builder
                    .or(q.itemCode.containsIgnoreCase(common))
                    .or(q.itemName.containsIgnoreCase(common))
                    .or(q.warehouseCode.containsIgnoreCase(common))
                    .or(q.warehouseName.containsIgnoreCase(common))
                    .or(q.itemGroup.stringValue().containsIgnoreCase(common))
                    .or(q.description.containsIgnoreCase(common))
                    .or(q.uom.containsIgnoreCase(common))
                    .or(q.totalQuantity.stringValue().containsIgnoreCase(common))
                    .or(q.holdQuantity.stringValue().containsIgnoreCase(common))
                    .or(q.availableQuantity.stringValue().containsIgnoreCase(common))
                    ;
        }

        // search filter
        WmsStockAllDTO filter = input.getFilter();
        if (filter.getItemCode() != null && !filter.getItemCode().isBlank()) {
            builder.and(q.itemCode.containsIgnoreCase(filter.getItemCode()));
        }
        if (filter.getItemName() != null && !filter.getItemName().isBlank()) {
            builder.and(q.itemName.containsIgnoreCase(filter.getItemName()));
        }
        if (filter.getWarehouseCode() != null && !filter.getWarehouseCode().isBlank()) {
            builder.and(q.warehouseCode.eq(filter.getWarehouseCode()));
        }
        if (filter.getWarehouseName() != null && !filter.getWarehouseName().isBlank()) {
            builder.and(q.warehouseName.containsIgnoreCase(filter.getWarehouseName()));
        }
        if (filter.getItemGroup() != null) {
            builder.and(q.itemGroup.stringValue().containsIgnoreCase(filter.getItemGroup().toString()));
        }
        if (filter.getDescription() != null && !filter.getDescription().isBlank()) {
            builder.and(q.description.containsIgnoreCase(filter.getDescription()));
        }
        if (filter.getUom() != null && !filter.getUom().isBlank()) {
            builder.and(q.uom.containsIgnoreCase(filter.getUom()));
        }
        if (filter.getTotalQuantity() != null) {
            builder.and(q.totalQuantity.stringValue().containsIgnoreCase(filter.getTotalQuantity().toString()));
        }
        if (filter.getHoldQuantity() != null) {
            builder.and(q.holdQuantity.stringValue().containsIgnoreCase(filter.getHoldQuantity().toString()));
        }
        if (filter.getAvailableQuantity() != null) {
            builder.and(q.availableQuantity.stringValue().containsIgnoreCase(filter.getAvailableQuantity().toString()));
        }

        // Khởi tạo query
        JPAQuery<WmsStockAllDTO> query = new JPAQuery<>(entityManager);
        query.from(q)
                .select(new QWmsStockAllDTO(
                        q.uid,
                        q.itemCode,
                        q.itemName,
                        q.warehouseCode,
                        q.warehouseName,
                        q.itemGroup,
                        q.description,
                        q.uom,
                        q.totalQuantity,
                        q.holdQuantity,
                        q.availableQuantity,
                        q.source
                ))
                .where(builder);
        // sort
        if (input.getSortProperty() != null && input.getSortOrder() != null) {
            PathBuilder<?> entityPath = new PathBuilder<>(QWmsStockAllEntity.class, q.getMetadata());
            Order order = input.getSortOrder().equalsIgnoreCase("asc") ? Order.ASC : Order.DESC;
            query.orderBy(new OrderSpecifier(order, entityPath.get(input.getSortProperty())));
        }

        // phân trang
        query
                .offset((long) pageNumber * pageSize)
                .limit(pageSize);

        List<WmsStockAllDTO> result = query.fetch();

        long total = new JPAQuery<>(entityManager)
                .from(q)
                .where(builder)
                .fetchCount();

        Page<WmsStockAllDTO> page = new PageImpl<>(result, PageRequest.of(pageNumber, pageSize), total);

        return new CommonResponse<>().success().data(page);
    }

    /**
     * Xuất excel cho danh sách tồn
     */
    @Transactional
    public byte[] exportStockToExcel() throws IOException {
        List<WmsStockAllEntity> data = wmsStockAllRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Tồn kho");

            // Dòng 0: Merge từ A1 đến C1, tạo 1 ô tổng hợp
            Row mergedHeaderRow = sheet.createRow(0);
            mergedHeaderRow.setHeightInPoints(25);
            Cell mergedCell = mergedHeaderRow.createCell(0);
            mergedCell.setCellValue("Thông tin tồn kho tổng hợp");
            CellStyle style = workbook.createCellStyle();
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            Font font = workbook.createFont();
            font.setBold(true);
            font.setFontHeightInPoints((short) 12);
            style.setFont(font);
            mergedCell.setCellStyle(style);
            // Merge từ cột A (0) đến J (9) trên dòng 1 (index 0)
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            // Dòng 1: Header chi tiết
            String[] headers = {"Mã VP", "Tên VP", "Mã kho", "Tên kho", "Nhóm VP", "Mô tả", "ĐVT", "Tổng SL", "SL giữ", "SL khả dụng"};
            Row headerRow = sheet.createRow(1);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(style);
            }

            // Dữ liệu từ dòng 2 trở đi
            int rowIdx = 2;
            for (WmsStockAllEntity item : data) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(item.getItemCode());
                row.createCell(1).setCellValue(item.getItemName());
                row.createCell(2).setCellValue(item.getWarehouseCode());
                row.createCell(3).setCellValue(item.getWarehouseName());
                row.createCell(4).setCellValue(item.getItemGroup());
                row.createCell(5).setCellValue(item.getDescription());
                row.createCell(6).setCellValue(item.getUom());
                row.createCell(7).setCellValue(item.getTotalQuantity() != null ? item.getTotalQuantity() : 0);
                row.createCell(8).setCellValue(item.getHoldQuantity() != null ? item.getHoldQuantity() : 0);
                row.createCell(9).setCellValue(item.getAvailableQuantity() != null ? item.getAvailableQuantity() : 0);
            }

            // Tự động điều chỉnh độ rộng các cột
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }


}
