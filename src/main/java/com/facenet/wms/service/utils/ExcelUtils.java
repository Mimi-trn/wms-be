package com.facenet.wms.service.utils;

import com.facenet.wms.service.exception.CustomException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExcelUtils {
    private static final Logger log = LogManager.getLogger(ExcelUtils.class);

    public static Double getNumberCellValue(Cell cell) {
        if (isEmpty(cell)) return null;
        switch (cell.getCellType()) {
            case STRING -> {
                try {
                    return Double.parseDouble(cell.getStringCellValue());
                } catch (Exception e) {
                    log.info(e.getMessage());
                    return null;
                }
            }
            case FORMULA -> {
                return switch (cell.getCachedFormulaResultType()) {
                    case STRING -> Double.parseDouble(cell.getStringCellValue());
                    case NUMERIC -> (double) Math.round(cell.getNumericCellValue());
                    default -> Double.parseDouble(cell.getCellFormula());
                };
            }
            default -> {
                return cell.getNumericCellValue();
            }
        }
    }

    public static String getStringCellValue(Cell cell) {
        if (isEmpty(cell)) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case FORMULA -> cell.getCellFormula();
            default -> String.valueOf(Double.valueOf(cell.getNumericCellValue()));
        };
    }

    public static Integer getIntegerCellValue(Cell cell) {
        if (isEmpty(cell)) return null;
        switch (cell.getCellType()) {
            case STRING -> {
                try {
                    return Integer.parseInt(cell.getStringCellValue());
                } catch (Exception e) {
                    log.info(e.getMessage());
                    return null;
                }
            }
            case FORMULA -> {
                return switch (cell.getCachedFormulaResultType()) {
                    case STRING -> Integer.parseInt(cell.getStringCellValue());
                    case NUMERIC -> (int) Math.round(cell.getNumericCellValue());
                    default -> Integer.parseInt(cell.getCellFormula());
                };
            }
            default -> {
                return Double.valueOf(cell.getNumericCellValue()).intValue();
            }
        }
    }

    //    public static void validateRowCsv(CSVRecord csvRecord, int start, int end) {
    //        for (int i = start; i <= end; i++) {
    //            if (csvRecord.get(i).trim().isEmpty())
    //                throw new CustomException(HttpStatus.BAD_REQUEST, "cell.must.not.empty", String.valueOf(i + 1), String.valueOf(csvRecord.getRecordNumber() + 1));
    //        }
    //    }

    public static LocalDateTime getDateTimeCell(Cell cell) {
        if (isEmpty(cell)) return null;
        LocalDateTime dateTime;
        try {
            dateTime = cell.getLocalDateTimeCellValue();
        } catch (Exception e) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "unparseable.date", getStringCellValue(cell));
        }
        return dateTime;
    }

    public static LocalDate getDateCell(Cell cell) {
        LocalDateTime date = getDateTimeCell(cell);
        return date == null ? null : date.toLocalDate();
    }

    public static boolean isEmpty(Cell cell) {
        return cell == null || cell.getCellType() == CellType.BLANK;
    }
}
