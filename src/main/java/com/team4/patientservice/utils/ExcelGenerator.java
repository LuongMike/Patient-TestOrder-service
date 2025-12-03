package com.team4.patientservice.utils;

import com.team4.patientservice.dto.TestOrderExcelDTO;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.util.List;

public class ExcelGenerator {

    public static byte[] generate(List<TestOrderExcelDTO> data) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Test Orders");

            Row header = sheet.createRow(0);
            String[] columns = {
                    "Id Test Order", "Patient Name", "Gender", "DOB", "Phone Number",
                    "Status", "Created By", "Created On", "Run By", "Run On"
            };

            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            int rowIdx = 1;
            for (TestOrderExcelDTO dto : data) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(dto.getId());
                row.createCell(1).setCellValue(dto.getPatientName());
                row.createCell(2).setCellValue(dto.getGender());
                row.createCell(3).setCellValue(dto.getDob().toString());
                row.createCell(4).setCellValue(dto.getPhone());
                row.createCell(5).setCellValue(dto.getStatus().name());
                row.createCell(6).setCellValue(dto.getCreatedBy());
                row.createCell(7).setCellValue(dto.getCreatedOn().toString());
                row.createCell(8).setCellValue(dto.getRunBy() != null ? dto.getRunBy() : "");
                row.createCell(9).setCellValue(
                        dto.getRunOn() != null ? dto.getRunOn().toString() : ""
                );
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel file!", e);
        }
    }
}
