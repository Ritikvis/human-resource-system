package com.hrms.Service;

import com.hrms.Entity.Designation;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


public class DesignationHelper {

    public static boolean checkExcelFormat(MultipartFile file) {
        String contentType = file.getContentType();
        assert contentType != null;
        return  contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    public static List<Designation> convertExcelToListProduct(InputStream is) throws IOException {
        List<Designation> list = new ArrayList<>();
        try (XSSFWorkbook workbook = new XSSFWorkbook(is)) {
            XSSFSheet sheet = workbook.getSheetAt(0);

            if (sheet == null) {
                throw new IllegalArgumentException("Sheet 'data' not found in the provided Excel file");
            }
            // Skip the first row (header)
            Iterator<Row> rowIterator = sheet.iterator();
            if (rowIterator.hasNext()) {
                rowIterator.next(); // Skip header row
            }
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                Designation designation1 = new Designation();

                Iterator<Cell> cellIterator = row.iterator();
                int cellIndex = 0;
                designation1.setStatus(true);

                while (cellIterator.hasNext()) {
                    Cell cell = cellIterator.next();
                    switch (cellIndex) {
                        case 0:
                            designation1.setDesignation(cell.getStringCellValue());
                            break;
                        case 1:
                            designation1.setStatus(true);
                            break;
                        default:
                            break;
                    }
                    cellIndex++;
                }
                list.add(designation1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
