package com.team4.patientservice.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.model.TestResult;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class TestOrderPdfService {

    public ByteArrayInputStream exportTestOrderToPdf(TestOrder order) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // --- 1. HEADER (Tên bệnh viện) ---
            Font hospitalNameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, new Color(0, 51, 102));
            Paragraph hospitalName = new Paragraph("LABORATORY MANAGEMENT SYSTEM", hospitalNameFont);
            hospitalName.setAlignment(Element.ALIGN_CENTER);
            document.add(hospitalName);

            Font addressFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            Paragraph address = new Paragraph("123 Medical Street, Health City | Hotline: 1900-1234", addressFont);
            address.setAlignment(Element.ALIGN_CENTER);
            document.add(address);

            document.add(new Paragraph("____________________________________________________________________________"));
            document.add(Chunk.NEWLINE);

            // --- 2. TIÊU ĐỀ PHIẾU ---
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(220, 53, 69)); // Màu đỏ
            Paragraph title = new Paragraph("PHIEU KET QUA XET NGHIEM", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(Chunk.NEWLINE);

            // --- 3. THÔNG TIN BỆNH NHÂN (Dùng bảng ẩn viền để căn đều) ---
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 1});

            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            addInfoRow(infoTable, "Ma phieu:", String.valueOf(order.getTestOrderId()), labelFont, valueFont);
            addInfoRow(infoTable, "Ngay chi dinh:", order.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), labelFont, valueFont);
            addInfoRow(infoTable, "Ho ten benh nhan:", order.getPatient().getFullName(), labelFont, valueFont);
            addInfoRow(infoTable, "Gioi tinh:", String.valueOf(order.getPatient().getGender()), labelFont, valueFont);
            addInfoRow(infoTable, "Nam sinh:", order.getPatient().getDateOfBirth().toString().substring(0, 10), labelFont, valueFont);
            addInfoRow(infoTable, "Bac si chi dinh:", "Dr. Assigned", labelFont, valueFont);

            document.add(infoTable);
            document.add(Chunk.NEWLINE);

            // --- 4. BẢNG KẾT QUẢ ---
            PdfPTable table = new PdfPTable(5); // 5 cột
            table.setWidthPercentage(100);
            table.setWidths(new int[]{3, 2, 2, 2, 2}); // Tỉ lệ rộng cột
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // Table Header
            String[] headers = {"Ten Xet Nghiem", "Ket Qua", "Don Vi", "Tri So Binh Thuong", "Danh gia"};
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);

            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(new Color(0, 102, 204)); // Màu xanh dương
                cell.setPadding(8);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(cell);
            }

            // Table Data
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            for (TestResult result : order.getTestResults()) {
                if (Boolean.TRUE.equals(result.getIsActive())) {
                    // Tên
                    addCell(table, result.getFlaggingSet().getName(), dataFont, Element.ALIGN_LEFT, false);

                    // Kết quả
                    String value = result.getValueNumeric() != null ? String.valueOf(result.getValueNumeric()) : result.getValueString();
                    if (value == null) value = "";

                    // Tô đậm nếu bất thường
                    boolean isAbnormal = Boolean.TRUE.equals(result.getIsAbnormal());
                    Font valueFontCell = isAbnormal ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.RED) : dataFont;

                    addCell(table, value, valueFontCell, Element.ALIGN_CENTER, false);
                    addCell(table, result.getUnit(), dataFont, Element.ALIGN_CENTER, false);
                    addCell(table, result.getRefRangeDisplay(), dataFont, Element.ALIGN_CENTER, false);

                    // Cờ báo (H/L)
                    String flag = result.getFlagCode() != null ? result.getFlagCode() : "";
                    addCell(table, flag, valueFontCell, Element.ALIGN_CENTER, isAbnormal);
                }
            }
            document.add(table);

            // --- 5. CHỮ KÝ ---
            document.add(Chunk.NEWLINE);
            PdfPTable footerTable = new PdfPTable(2);
            footerTable.setWidthPercentage(100);

            PdfPCell emptyCell = new PdfPCell(new Phrase(""));
            emptyCell.setBorder(Rectangle.NO_BORDER);
            footerTable.addCell(emptyCell);

            PdfPCell signatureCell = new PdfPCell();
            signatureCell.setBorder(Rectangle.NO_BORDER);
            signatureCell.addElement(new Paragraph("Ngay " + java.time.LocalDate.now(), valueFont));
            signatureCell.addElement(new Paragraph("TRUONG KHOA XET NGHIEM", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)));
            signatureCell.addElement(Chunk.NEWLINE);
            signatureCell.addElement(Chunk.NEWLINE);
            signatureCell.addElement(new Paragraph("(Ky va ghi ro ho ten)", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10)));

            footerTable.addCell(signatureCell);
            document.add(footerTable);

            document.close();

        } catch (DocumentException e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private void addInfoRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPaddingBottom(5);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value : "", valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPaddingBottom(5);
        table.addCell(valueCell);
    }

    private void addCell(PdfPTable table, String text, Font font, int align, boolean highlight) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", font));
        cell.setPadding(6);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (highlight) {
            cell.setBackgroundColor(new Color(255, 235, 238)); // Màu hồng nhạt cảnh báo
        }
        table.addCell(cell);
    }
}