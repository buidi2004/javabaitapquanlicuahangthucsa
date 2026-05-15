package helper;

import java.io.FileOutputStream;
import java.util.List;
import model.SanPham;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelHelper {

    public static boolean exportSanPham(List<SanPham> list, String path) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Danh sach san pham");

            // Header style
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Header row
            String[] headers = {"Ma SP", "Ten SP", "Loai Hang", "Don Vi Tinh", "Gia Nhap", "Gia Ban", "So Luong Ton", "Han Su Dung", "Ma NCC"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int rowNum = 1;
            for (SanPham sp : list) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(sp.getMaSP());
                row.createCell(1).setCellValue(sp.getTenSP());
                row.createCell(2).setCellValue(sp.getLoaiHang());
                row.createCell(3).setCellValue(sp.getDonViTinh());
                row.createCell(4).setCellValue(sp.getGiaNhap());
                row.createCell(5).setCellValue(sp.getGiaBan());
                row.createCell(6).setCellValue(sp.getSoLuongTon());
                row.createCell(7).setCellValue(sp.getHanSuDung() != null ? sp.getHanSuDung() : "");
                row.createCell(8).setCellValue(sp.getMaNCC() != null ? sp.getMaNCC() : "");
            }

            // Auto size columns
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(path)) {
                wb.write(fos);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
