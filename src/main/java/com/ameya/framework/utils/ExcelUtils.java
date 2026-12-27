package com.ameya.framework.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads an .xlsx sheet into a list of rows.
 * Row 1 of the sheet = column headers. Every following row becomes a Map(header -> cell value).
 * DataFormatter returns every cell as the text you see in Excel (numbers, dates, text alike).
 */
public final class ExcelUtils {

    private ExcelUtils() { }

    public static List<Map<String, String>> readSheet(String filePath, String sheetName) {
        List<Map<String, String>> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (InputStream in = Files.newInputStream(Paths.get(filePath));
             Workbook workbook = WorkbookFactory.create(in)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + filePath);
            }
            Row header = sheet.getRow(sheet.getFirstRowNum());
            if (header == null) {
                return rows;
            }
            int columnCount = header.getLastCellNum();

            for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                Map<String, String> data = new LinkedHashMap<>();
                boolean hasData = false;
                for (int c = 0; c < columnCount; c++) {
                    String key = formatter.formatCellValue(header.getCell(c)).trim();
                    String value = formatter.formatCellValue(row.getCell(c)).trim();
                    if (!key.isEmpty()) {
                        data.put(key, value);
                        if (!value.isEmpty()) {
                            hasData = true;
                        }
                    }
                }
                if (hasData) {          // skip completely blank rows
                    rows.add(data);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read Excel file: " + filePath, e);
        }
        return rows;
    }
}
