package com.facenet.wms.service;

import com.facenet.wms.domain.QVendorEntity;
import com.facenet.wms.domain.VendorEntity;
import com.facenet.wms.repository.VendorRepository;
import com.facenet.wms.repository.custom.VendorCustomRepository;
import com.facenet.wms.service.dto.VendorDTO;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.mapper.VendorMapper;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Service
public class VendorService {
    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private VendorCustomRepository vendorCustomRepository;

    @Autowired
    private VendorMapper vendorMapper;

    @Autowired
    private MDMService mdmService;

    @Autowired
    private EntityManager entityManager;


    public ResponseEntity<?> getAllVendorCode() {
        List<VendorDTO> listVendor = vendorMapper.toDto(vendorRepository.findAllByIsActiveIsTrue());
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get all vendor successfully").data(listVendor));
    }

    //TODO xem lại luồng lấy đơn vị tính từ nhà cung cấp
    // Đổi thành gọi api từ mdm
    public ResponseEntity<?> search(PageFilterInput2<VendorDTO> filterInput) {
        QVendorEntity qVendorEntity = QVendorEntity.vendorEntity;

        VendorDTO filter = filterInput.getFilter();
        int page = filterInput.getPageNumber();
        int size = filterInput.getPageSize();

        long offset = (long) page * size;

        JPAQuery<VendorDTO> query = new JPAQuery<>(entityManager);

        query.select(qVendorEntity).from(qVendorEntity);

        BooleanBuilder builder = new BooleanBuilder();

        if (filter.getVendorCode() != null && !filter.getVendorCode().isEmpty()) {
            builder.and(qVendorEntity.vendorCode.containsIgnoreCase(filter.getVendorCode().trim()));
        }
        if (filter.getVendorName() != null && !filter.getVendorName().isEmpty()) {
            builder.and(qVendorEntity.vendorName.containsIgnoreCase(filter.getVendorName().trim()));
        }
        if (filter.getAddress() != null && !filter.getAddress().isEmpty()) {
            builder.and(qVendorEntity.address.containsIgnoreCase(filter.getAddress().trim()));
        }
        if (filter.getPhone() != null && !filter.getPhone().isEmpty()) {
            builder.and(qVendorEntity.phone.containsIgnoreCase(filter.getPhone().trim()));
        }
        if (filter.getEmail() != null && !filter.getEmail().isEmpty()) {
            builder.and(qVendorEntity.email.eq(filter.getEmail().trim()));
        }

        if (filterInput.getCommon() != null && !filterInput.getCommon().isEmpty()) {
            String kw = "%" + filterInput.getCommon().toLowerCase() + "%";
            builder.and(qVendorEntity.vendorName.lower().like(kw)
                .or(qVendorEntity.vendorCode.lower().like(kw)));
        }

        query.where(builder);

        JPAQuery<Long> countQuery = new JPAQuery<>(entityManager);
        long total = countQuery.select(qVendorEntity.count())
            .from(qVendorEntity)
            .where(builder)
            .fetchOne();

        List<VendorDTO> list = query
            .offset(offset)
            .limit(size)
            .orderBy(qVendorEntity.vendorName.asc())
            .fetch();

        // PageImpl
        PageImpl<VendorDTO> result = new PageImpl<>(list, PageRequest.of(page, size), total);

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true).data(result)
        );
    }

    public ResponseEntity<?> create(VendorDTO dto) {

        if(dto.getVendorName() == null || dto.getVendorName().isEmpty()) {
            return ResponseEntity.ok().body(
                new CommonResponse<>().errorCode("400").message("Tên nhà cung cấp không được để trống!").isOk(false)
            );
        }

        VendorEntity vendor = vendorMapper.toEntity(dto);
        vendor.setVendorCode(UUID.randomUUID().toString().substring(0, 8));
        vendorRepository.save(vendor);

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }

    public ResponseEntity<?> update(VendorDTO dto) {
        VendorEntity vendor = vendorRepository.findByVendorCode(dto.getVendorCode());
        vendor.setVendorName(dto.getVendorName());
        vendor.setAddress(dto.getAddress());
        vendor.setEmail(dto.getEmail());
        vendor.setPhone(dto.getPhone());
        vendor.setNote(dto.getNote());
        vendor.setTaxCode(dto.getTaxCode());
        vendorRepository.save(vendor);

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }

    public ResponseEntity<?> delete(String vendorCode) {
        VendorEntity vendor = vendorRepository.findByVendorCode(vendorCode);
        vendorRepository.delete(vendor);

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }

    public byte[] exportExcelVendor() {

        List<VendorEntity> reportData = vendorRepository.findAll();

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
        titleCell.setCellValue("DANH SÁCH NHÀ CUNG CẤP");
        titleCell.setCellStyle(titleStyle);
        rowTitle.setHeightInPoints(25);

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

        String[] columns = {"Mã nhà cung cấp","Tên nhà cung cấp","Địa chỉ","SĐT","Email", "Mã số thuế","Ghi chú"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
        }

        // ======================================
        //  4. GHI DỮ LIỆU
        // ======================================
        int rowIdx = headerRowNum + 1;
        for (VendorEntity dto : reportData) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(safeStr(dto.getVendorCode()));
            row.createCell(1).setCellValue(safeStr(dto.getVendorName()));
            row.createCell(2).setCellValue(safeStr(dto.getAddress()));
            row.createCell(3).setCellValue(safeStr(dto.getPhone()));
            row.createCell(4).setCellValue(safeStr(dto.getEmail()));
            row.createCell(5).setCellValue(safeStr(dto.getTaxCode()));
            row.createCell(6).setCellValue(safeStr(dto.getNote()));

        }

        // ======================================
        //  5. FIX CỘT
        // ======================================
        int[] widths = {4000,9000,3000,4000,5000,5000};
        for(int i=0;i<widths.length;i++) sheet.setColumnWidth(i, widths[i]);

        // ======================================
        //  6. DẢI CHỮ KÝ
        // ======================================
        int sigStart = rowIdx + 2;
        int colLeftStart = 0, colLeftEnd = 2;
        int colRightStart = 3, colRightEnd = 5;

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
        Cell leftTitle = row2.createCell(colLeftStart); leftTitle.setCellValue("Người lâp"); leftTitle.setCellStyle(centerBold);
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

}
