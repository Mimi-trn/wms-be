package com.facenet.wms.service;

import com.facenet.wms.domain.StockLocationEntity;
import com.facenet.wms.domain.VendorEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.StockLocationCustomRepository;
import com.facenet.wms.service.dto.ImportExportReportDTO;
import com.facenet.wms.service.dto.StockLocationDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockLocationService {

    private final StockLocationCustomRepository stockLocationCustomRepository;

    @Autowired
    private StockLocationRepository stockLocationRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemExportRepository itemExportRepository;

    @Autowired
    private ItemGroupRepository itemGroupRepository;

    @Autowired
    private VendorRepository vendorRepository;

    public ResponseEntity<CommonResponse> listStockByWarehouseCode(PageFilterInput<StockLocationDTO> filterInput) {
        Pageable pageable = filterInput.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(filterInput.getPageIndex(), filterInput.getPageSize());

        Page<StockLocationDTO> result = stockLocationCustomRepository.getAllByWarehouseCode(filterInput, pageable);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new PageResponse<List<StockLocationDTO>>(result.getTotalElements()).success().data(result.getContent()));
    }

    public ResponseEntity<CommonResponse> getAll(PageFilterInput<StockLocationDTO> filterInput) {

        Pageable pageable = PageRequest.of(filterInput.getPageNumber(), filterInput.getPageSize());
        StockLocationDTO filter = filterInput.getFilter();

        Page<StockLocationEntity> page = stockLocationRepository.findAllStock(
            filter.getWarehouseCode(),
            filter.getItemCode(),
            filterInput.getCommon(),
            pageable
        );

        Page<StockLocationEntity> data = new PageImpl<>(page.getContent(), pageable, page.getTotalElements());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().errorCode("00").message("tc").isOk(true).data(data.getContent()));
    }

    public ResponseEntity<?> getImportExportReport(PageFilterInput<ImportExportReportDTO> input) {

        Instant startDate = input.getFilter().getStartDate();
        Instant endDate = input.getFilter().getEndDate();

        List<Object[]> allItems = new ArrayList<>();
        if (startDate != null && endDate != null) {
            allItems = itemRepository.findAllForPoReportWithDate(startDate, endDate, input.getFilter().getVendorCode());
        }
        else if (startDate == null && endDate == null ) {
            allItems = itemRepository.findAllForPoReport(input.getFilter().getVendorCode());
        }

        List<ImportExportReportDTO> reportData = new ArrayList<>();

        for (Object[] row : allItems) {
            ImportExportReportDTO dto = new ImportExportReportDTO();
            dto.setItemCode((String) row[0]);
            dto.setItemName((String) row[1]);
            dto.setUom((String) row[2]);
            dto.setVendorName((String) row[3]);
            dto.setItemType((String) row[4]);
            dto.setTotalPoQuantity((Double) row[5]);
            dto.setTotalImportPoQuantity((Double) row[6]);
            reportData.add(dto);
        }

        int page = input.getPageNumber();
        int size = input.getPageSize();

        if (page == 0 && size == 0) {
            return ResponseEntity.ok(
                new CommonResponse()
                    .errorCode("00")
                    .isOk(true)
                    .message("SC")
                    .data(reportData)
            );
        }

        int start = page * size;
        int end = Math.min(start + size, reportData.size());

        List<ImportExportReportDTO> pagedList;
        if (start >= reportData.size()) {
            pagedList = Collections.emptyList();
        } else {
            pagedList = reportData.subList(start, end);
        }

        Page<ImportExportReportDTO> resultPage =
            new PageImpl<>(pagedList, PageRequest.of(page, size), reportData.size());

        return ResponseEntity.ok(
            new CommonResponse()
                .errorCode("00")
                .isOk(true)
                .message("SC")
                .data(resultPage)
        );

    }

    public byte[] exportExcelImportExportReport(PageFilterInput<ImportExportReportDTO> input) {
        ResponseEntity<?> responseEntity = getImportExportReport(input);
        CommonResponse commonResponse = (CommonResponse) responseEntity.getBody();
        List<ImportExportReportDTO> reportData = (List<ImportExportReportDTO>) commonResponse.getData();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Import-Export Report");

        // ======================================
        //  1. CHÈN LOGO
        // ======================================
        try {
            InputStream logoStream = getClass().getResourceAsStream("/img/logo.png");
            if (logoStream == null) throw new RuntimeException("Không tìm thấy logo.png!");
            byte[] logoBytes = logoStream.readAllBytes();
            logoStream.close();

            int pictureIdx = workbook.addPicture(logoBytes, Workbook.PICTURE_TYPE_PNG);
            CreationHelper helper = workbook.getCreationHelper();
            Drawing<?> drawing = sheet.createDrawingPatriarch();
            ClientAnchor anchor = helper.createClientAnchor();
            anchor.setCol1(0); anchor.setRow1(0);
            anchor.setCol2(2); anchor.setRow2(4);
            anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
            drawing.createPicture(anchor, pictureIdx);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ======================================
        //  2. TIÊU ĐỀ MERGE A–F
        // ======================================
        Row rowTitle = sheet.createRow(5);
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 5));

        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true); titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);
        titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        Cell titleCell = rowTitle.createCell(0);
        titleCell.setCellValue("BÁO CÁO VẬT TƯ NHẬP KHO THEO NCC");
        titleCell.setCellStyle(titleStyle);
        rowTitle.setHeightInPoints(25);

        // ======================================
        //  2b. DÒNG NGÀY THÁNG MERGE A–F
        // ======================================
        Row rowDate = sheet.createRow(6);
        sheet.addMergedRegion(new CellRangeAddress(6, 6, 0, 5));

        CellStyle dateRangeStyle = workbook.createCellStyle();
        Font dateRangeFont = workbook.createFont();
        dateRangeFont.setItalic(true);
        dateRangeFont.setFontHeightInPoints((short) 12);
        dateRangeStyle.setFont(dateRangeFont);
        dateRangeStyle.setAlignment(HorizontalAlignment.CENTER);

        Cell dateRangeCell = rowDate.createCell(0);
        String startDateStr = input.getFilter().getStartDate() != null ?
            LocalDateTime.ofInstant(input.getFilter().getStartDate(), ZoneId.systemDefault()).toLocalDate().toString() : "...";
        String endDateStr = input.getFilter().getEndDate() != null ?
            LocalDateTime.ofInstant(input.getFilter().getEndDate(), ZoneId.systemDefault()).toLocalDate().toString() : "...";

        dateRangeCell.setCellValue("Từ " + startDateStr + " đến " + endDateStr);
        dateRangeCell.setCellStyle(dateRangeStyle);
        rowDate.setHeightInPoints(20);

        // ======================================
        //  3. HEADER BẢNG
        // ======================================
        int headerRowNum = 7;
        Row headerRow = sheet.createRow(headerRowNum);

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        String[] columns = {"Mã hàng hóa","Tên hàng hóa","Đơn vị", "Loại","Tổng mua","Tổng nhập" ,"Nhà cung cấp"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
        }

        // ======================================
        //  4. GHI DỮ LIỆU
        // ======================================
        int rowIdx = headerRowNum + 1;
        for (ImportExportReportDTO dto : reportData) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(safeStr(dto.getItemCode()));
            row.createCell(1).setCellValue(safeStr(dto.getItemName()));
            row.createCell(2).setCellValue(safeStr(dto.getUom()));
            row.createCell(3).setCellValue(safeStr(dto.getItemType()));
            row.createCell(4).setCellValue(safeNum(dto.getTotalPoQuantity()));
            row.createCell(5).setCellValue(safeNum(dto.getTotalImportPoQuantity()));
            row.createCell(6).setCellValue(safeStr(dto.getVendorName()));
        }

        // ======================================
        //  5. FIX CỘT
        // ======================================
        int[] widths = {4000,9000,3000,4000,5000,5000, 5000};
        for(int i=0;i<widths.length;i++) sheet.setColumnWidth(i, widths[i]);

        // ======================================
        //  6. DẢI CHỮ KÝ
        // ======================================
        int sigStart = rowIdx + 2;
        int colLeftStart = 0, colLeftEnd = 2;
        int colRightStart = 3, colRightEnd = 6;

        for (int i = 0; i < 4; i++) {
            if(sheet.getRow(sigStart + i) == null) sheet.createRow(sigStart + i);
            sheet.addMergedRegion(new CellRangeAddress(sigStart+i, sigStart+i, colLeftStart, colLeftEnd));
            sheet.addMergedRegion(new CellRangeAddress(sigStart+i, sigStart+i, colRightStart, colRightEnd));
        }

        // Style
        CellStyle centerBold = workbook.createCellStyle();
        Font boldFont = workbook.createFont();
        boldFont.setBold(true); boldFont.setFontHeightInPoints((short)12);
        centerBold.setFont(boldFont); centerBold.setAlignment(HorizontalAlignment.CENTER);

        CellStyle centerNormal = workbook.createCellStyle();
        centerNormal.setAlignment(HorizontalAlignment.CENTER);

        CellStyle dateStyle = workbook.createCellStyle();
        Font dateFont = workbook.createFont();
        dateFont.setItalic(true); dateFont.setFontHeightInPoints((short)12);
        dateStyle.setFont(dateFont); dateStyle.setAlignment(HorizontalAlignment.RIGHT);

        // Dòng 1
        Row row1 = sheet.getRow(sigStart);
        Cell rightDate = row1.createCell(colRightStart);
        rightDate.setCellValue("..., ngày ... tháng ... năm ...");
        rightDate.setCellStyle(dateStyle);

        // Dòng 2: chức danh
        Row row2 = sheet.getRow(sigStart +1);
        Cell leftTitle = row2.createCell(colLeftStart); leftTitle.setCellValue("Thủ kho"); leftTitle.setCellStyle(centerBold);
        Cell rightTitle = row2.createCell(colRightStart); rightTitle.setCellValue("Giám đốc"); rightTitle.setCellStyle(centerBold);

        // Dòng 3: khoảng trống để ký
        sheet.getRow(sigStart+2).setHeightInPoints(50);

        // Dòng 4: ghi chú
        Row row4 = sheet.getRow(sigStart+3);
        Cell leftNote = row4.createCell(colLeftStart); leftNote.setCellValue("(Ký, ghi rõ họ tên)"); leftNote.setCellStyle(centerNormal);
        Cell rightNote = row4.createCell(colRightStart); rightNote.setCellValue("(Ký, ghi rõ họ tên)"); rightNote.setCellStyle(centerNormal);

        // ======================================
        //  7. TRẢ FILE
        // ======================================
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.write(output);
            workbook.close();
            return output.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất Excel", e);
        }
    }

    private String safeStr(String v) {
        return v == null ? "" : v;
    }

    private double safeNum(Double v) {
        return v == null ? 0 : v;
    }

    public ResponseEntity<?> getVendor() {
        List<VendorEntity> vendors = vendorRepository.findAll();
        return ResponseEntity.ok(
            new CommonResponse()
                .errorCode("00")
                .isOk(true)
                .message("SC")
                .data(vendors)
        );
    }
}
