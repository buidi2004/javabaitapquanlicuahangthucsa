package helper;

import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import model.ChiTietHoaDon;
import model.HoaDon;

public class FileHelper {

    public static void printInvoiceHTML(HoaDon hd, List<ChiTietHoaDon> details) {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333; max-width: 800px; margin: 0 auto; padding: 20px; }");
        html.append(".header { text-align: center; border-bottom: 2px solid #007bff; padding-bottom: 10px; margin-bottom: 20px; }");
        html.append(".header h1 { color: #007bff; margin: 0; }");
        html.append(".info { display: flex; justify-content: space-between; margin-bottom: 20px; }");
        html.append(".info div { width: 45%; }");
        html.append("table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }");
        html.append("th { background-color: #f8f9fa; border-bottom: 2px solid #dee2e6; padding: 12px; text-align: left; }");
        html.append("td { border-bottom: 1px solid #dee2e6; padding: 12px; }");
        html.append(".total { text-align: right; font-size: 1.2rem; font-weight: bold; color: #007bff; }");
        html.append(".footer { text-align: center; margin-top: 40px; font-style: italic; color: #6c757d; }");
        html.append("@media print { .print-btn { display: none; } }");
        html.append(".print-btn { background: #28a745; color: white; border: none; padding: 10px 20px; cursor: pointer; border-radius: 5px; font-size: 16px; margin-bottom: 20px; }");
        html.append("</style></head><body>");
        
        html.append("<button class='print-btn' onclick='window.print()'>🖨️ IN HÓA ĐƠN</button>");

        html.append("<div class='header'>");
        html.append("<h1>HÓA ĐƠN BÁN HÀNG</h1>");
        html.append("<p>Cửa Hàng Vật Tư Nông Nghiệp - Gen 3 Management</p>");
        html.append("</div>");

        html.append("<div class='info'>");
        html.append("<div>");
        html.append("<p><strong>Mã HĐ:</strong> ").append(hd.getMaHD()).append("</p>");
        html.append("<p><strong>Ngày lập:</strong> ").append(hd.getNgayLap()).append("</p>");
        html.append("</div>");
        html.append("<div>");
        html.append("<p><strong>Khách hàng:</strong> ").append(hd.getMaKH() != null ? hd.getMaKH() : "Khách vãng lai").append("</p>");
        html.append("<p><strong>Người lập:</strong> ").append(hd.getNguoiLap()).append("</p>");
        html.append("</div>");
        html.append("</div>");

        html.append("<table>");
        html.append("<thead><tr><th>Sản phẩm</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr></thead>");
        html.append("<tbody>");
        for (ChiTietHoaDon ct : details) {
            html.append("<tr>");
            html.append("<td>").append(ct.getTenSP()).append("</td>");
            html.append("<td>").append(ct.getSoLuong()).append("</td>");
            html.append("<td>").append(FormatHelper.formatCurrency(ct.getDonGia())).append("</td>");
            html.append("<td>").append(FormatHelper.formatCurrency(ct.getThanhTien())).append("</td>");
            html.append("</tr>");
        }
        html.append("</tbody>");
        html.append("</table>");

        html.append("<div class='total'>");
        html.append("<p>TỔNG CỘNG: ").append(FormatHelper.formatCurrency(hd.getTongTien())).append("</p>");
        html.append("</div>");

        html.append("<div class='footer'>");
        html.append("<p>Cảm ơn quý khách đã tin tưởng và sử dụng dịch vụ của chúng tôi!</p>");
        html.append("<p>Hẹn gặp lại quý khách!</p>");
        html.append("</div>");

        html.append("</body></html>");

        String fileName = "Invoice_" + hd.getMaHD() + ".html";
        File file = new File(fileName);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(html.toString());
            Desktop.getDesktop().browse(file.toURI());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
