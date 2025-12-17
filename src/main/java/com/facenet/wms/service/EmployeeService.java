package com.facenet.wms.service;

import com.facenet.wms.domain.EmployeeEntity;
import com.facenet.wms.repository.EmployeeRepository;
import com.facenet.wms.repository.custom.EmployeeCustomRepository;
import com.facenet.wms.service.dto.EmployeeDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Service
public class EmployeeService {
    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    @Autowired
    EmployeeCustomRepository employeeCustomRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public CommonResponse getAll(PageFilterInput<EmployeeDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageNumber(), input.getPageSize());
        }
        Page<EmployeeDTO> employeeDTOS = employeeCustomRepository.getAllEmployee(input, pageable);
        return new PageResponse().data(employeeDTOS.getContent()).dataCount(employeeDTOS.getTotalElements()).success();
    }

    public CommonResponse getAllV2(PageFilterInput2<EmployeeDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageNumber(), input.getPageSize());
        }
        Page<EmployeeDTO> employeeDTOS = employeeCustomRepository.getAllEmployeeV2(input, pageable);
        return new PageResponse().data(employeeDTOS.getContent()).dataCount(employeeDTOS.getTotalElements()).success();
    }

    public ResponseEntity<?> create(EmployeeDTO input) {
        EmployeeEntity employee = new EmployeeEntity();
        employee.setEmployeeCode(UUID.randomUUID().toString().substring(0, 6));
        employee.setEmployeeName(input.getEmployeeName());
        employee.setEmployeePhone(input.getEmployeePhone());
        employee.setEmployeeAddress(input.getEmployeeAddress());
        employee.setEmployeePosition(input.getEmployeePosition());
        employeeRepository.save(employee);

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }

    public ResponseEntity<?> update(EmployeeDTO input) {
        EmployeeEntity employee = employeeRepository.findByEmployeeCode(input.getEmployeeCode());
        employee.setEmployeeName(input.getEmployeeName());
        employee.setEmployeePhone(input.getEmployeePhone());
        employee.setEmployeeAddress(input.getEmployeeAddress());
        employee.setEmployeePosition(input.getEmployeePosition());
        employeeRepository.save(employee);

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }

    public ResponseEntity<?> delete(String employeeCode) {
        EmployeeEntity employee = employeeRepository.findByEmployeeCode(employeeCode);

        employeeRepository.delete(employee);

        return ResponseEntity.ok().body(
            new CommonResponse<>().errorCode("00").message("SC").isOk(true)
        );
    }

    public byte[] exportExcelEmployee() {

        List<EmployeeEntity> reportData = employeeRepository.findAll();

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
        titleCell.setCellValue("DANH SÁCH NHÂN VIÊN");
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

        String[] columns = {"Mã nhân viên","Tên nhân viên","SĐT","Địa chỉ","Email","Chức vụ"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
        }

        // ======================================
        //  4. GHI DỮ LIỆU
        // ======================================
        int rowIdx = headerRowNum + 1;
        for (EmployeeEntity dto : reportData) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(safeStr(dto.getEmployeeCode()));
            row.createCell(1).setCellValue(safeStr(dto.getEmployeeName()));
            row.createCell(2).setCellValue(safeStr(dto.getEmployeePhone()));
            row.createCell(3).setCellValue(safeStr(dto.getEmployeeAddress()));
            row.createCell(4).setCellValue(safeStr(dto.getEmployeeEmail()));
            if (dto.getEmployeePosition() == 1)
                row.createCell(5).setCellValue("Quản lý");
            else if (dto.getEmployeePosition() == 2)
                row.createCell(5).setCellValue("Nhân viên kho");
            else if (dto.getEmployeePosition() == 3)
                row.createCell(5).setCellValue("Nhân viên QC");
            else {
                row.createCell(5).setCellValue("Khác");
            }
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
