package com.facenet.wms.service.utils;

import com.facenet.wms.domain.ItemEntity;
import com.facenet.wms.repository.InventoryFormRepository;
import com.facenet.wms.repository.ItemRepository;
import com.facenet.wms.service.ItemService;
import com.facenet.wms.service.LocationService;
import com.facenet.wms.service.dto.ItemDTO;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class ExcelHandle {
    @Autowired
    ItemService itemService;
    @Autowired
    InventoryFormRepository inventoryFormRepository;
    @Autowired
    LocationService locationService;
    @Autowired
    ItemRepository itemRepository;

    public List<ItemDTO> readItemFromExcel(InputStream file) throws IOException, ParseException{
        XSSFWorkbook workbook = new XSSFWorkbook(file);

        Sheet sheet = workbook.getSheetAt(0);
        List<ItemDTO> dtoList = new ArrayList<>();

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            ItemDTO itemDTO = new ItemDTO();
            itemDTO.setInventoryFormCode(ExcelUtils.getStringCellValue(row.getCell(0)));
            itemDTO.setProductCode(ExcelUtils.getStringCellValue(row.getCell(1)));
            itemDTO.setItemName(ExcelUtils.getStringCellValue(row.getCell(2)));
            itemDTO.setDescription(ExcelUtils.getStringCellValue(row.getCell(3)));
            itemDTO.setUom(ExcelUtils.getStringCellValue(row.getCell(4)));
            itemDTO.setInventoryQuantity(ExcelUtils.getNumberCellValue(row.getCell(6)));

            ItemEntity item = itemRepository.findByInventoryFormCodeAndProductCodeAndIsActiveTrue(itemDTO.getInventoryFormCode(), itemDTO.getProductCode());
            itemDTO.setInventoryRequestCode(item.getInventoryRequestCode());
            itemDTO.setId(item.getId());
            itemDTO.setRemainQuantity(item.getRemainQuantity());
//            CoittDTO coittDTO = new CoittDTO();
//            coittDTO.setProductCode(itemDTO.getProductCode());
//            PageFilterInput2<CoittDTO> input2 = new PageFilterInput2<>();
//            input2.setPageNumber(0);
//            input2.setPageSize(0);
//            input2.setFilter(coittDTO);
//            PageResponse<List<CoittDTO>> pageResponse = itemService.getItemInWarehouse(input2, inventoryFormDTO.getWarehouseId());
//            if (pageResponse.getData().get(0) != null) {
//                itemDTO.setRemainQuantity(pageResponse.getData().get(0).getQuantity());
//            } else {
//                throw new CustomException(HttpStatus.NOT_FOUND, "invalid.param");
//            }
            dtoList.add(itemDTO);
        }
        return dtoList;
    }
    public XSSFWorkbook writeItemToExcel(List<ItemDTO> itemDTOList) {
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("Item List");
        XSSFRow row = sheet.createRow(0);
        row.createCell(0).setCellValue("Mã phiếu kiểm kê");
        row.createCell(1).setCellValue("Mã hàng hóa");
        row.createCell(2).setCellValue("Tên hàng hóa");
        row.createCell(3).setCellValue("Mô tả hàng hóa");
        row.createCell(4).setCellValue("Đơn vị tính");
        row.createCell(5).setCellValue("Số lượng theo sổ");
        row.createCell(6).setCellValue("Số lượng kiểm kê");
        row.createCell(7).setCellValue("Số lượng chênh lệch");
        row.createCell(8).setCellValue("Xử lý");

        int rowIndex = 1;

        for (ItemDTO itemDTO : itemDTOList) {
            int cellIndex = 0;
            XSSFRow dataRow = sheet.createRow(rowIndex);
            dataRow.createCell(cellIndex).setCellValue(itemDTO.getInventoryFormCode());
            dataRow.createCell(++cellIndex).setCellValue(itemDTO.getProductCode());
            dataRow.createCell(++cellIndex).setCellValue(itemDTO.getItemName());
            dataRow.createCell(++cellIndex).setCellValue(itemDTO.getDescription());
            dataRow.createCell(++cellIndex).setCellValue(itemDTO.getUom());
            dataRow.createCell(++cellIndex).setCellValue(itemDTO.getRemainQuantity());
            ++cellIndex;
            if (itemDTO.getInventoryQuantity() != null) {
                dataRow.createCell(cellIndex).setCellValue(itemDTO.getInventoryQuantity());
            }
            ++cellIndex;
            if (itemDTO.getInventoryQuantity() != null) {
                dataRow.createCell(cellIndex).setCellValue(itemDTO.getDifferenceQuantity());
            }
            if (itemDTO.getInventoryStatus() != null && itemDTO.getInventoryStatus() == 1) {
                dataRow.createCell(++cellIndex).setCellValue("Nhập kho, chưa hoàn thành");
            } else if (itemDTO.getInventoryStatus() != null && itemDTO.getInventoryStatus() == 2) {
                dataRow.createCell(++cellIndex).setCellValue("Xuất kho, chưa hoàn thành");
            } else if (itemDTO.getInventoryStatus() != null && itemDTO.getInventoryStatus() == 3) {
                dataRow.createCell(++cellIndex).setCellValue("Nhập kho, đã hoàn thành");
            } else if (itemDTO.getInventoryStatus() != null && itemDTO.getInventoryStatus() == 4){
                dataRow.createCell(++cellIndex).setCellValue("Xuất kho, đã hoàn thành");
            } else if (itemDTO.getInventoryStatus() != null && itemDTO.getInventoryStatus() == 0){
                dataRow.createCell(++cellIndex).setCellValue("Hoàn thành");
            }
        }
        return workbook;
    }
}
