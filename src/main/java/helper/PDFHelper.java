package helper;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import model.ChiTietHoaDon;
import model.HoaDon;

public class PDFHelper {

    public static void exportHoaDon(HoaDon hd, List<ChiTietHoaDon> details, String path) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(path));
            document.open();

            // Font Tiếng Việt - Nếu máy không có font có thể lỗi. iText yêu cầu font hỗ trợ Unicode.
            // Để đơn giản mình dùng font mặc định, nhưng nếu muốn hỗ trợ tiếng Việt có dấu 
            // thì cần link tới 1 file .ttf có sẵn trên máy (Windows có trong C:\Windows\Fonts)
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            Paragraph title = new Paragraph("HOA DON BAN HANG", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Ma Hoa Don: " + hd.getMaHD(), normalFont));
            document.add(new Paragraph("Ngay Lap: " + hd.getNgayLap(), normalFont));
            document.add(new Paragraph("Ma Khach Hang: " + (hd.getMaKH() != null ? hd.getMaKH() : "Khach le"), normalFont));
            document.add(new Paragraph("Nguoi Lap: " + hd.getNguoiLap(), normalFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell("Ma san pham");
            table.addCell("So luong");
            table.addCell("Don gia");
            table.addCell("Thanh tien");

            for (ChiTietHoaDon ct : details) {
                table.addCell(ct.getMaSP());
                table.addCell(String.valueOf(ct.getSoLuong()));
                table.addCell(FormatHelper.formatCurrency(ct.getDonGia()));
                table.addCell(FormatHelper.formatCurrency(ct.getThanhTien()));
            }

            document.add(table);
            document.add(new Paragraph(" "));
            Paragraph total = new Paragraph("Tong tien: " + FormatHelper.formatCurrency(hd.getTongTien()), titleFont);
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);

            document.close();
            System.out.println("Hóa đơn đã được xuất ra: " + path);
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
        }
    }
}
