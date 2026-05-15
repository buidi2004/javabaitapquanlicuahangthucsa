package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.ChiTietHoaDon;
import model.HoaDon;

public class HoaDonDAO {
    private Connection connection;

    public HoaDonDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<HoaDon> getAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon ORDER BY NgayLap DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new HoaDon(
                    rs.getString("MaHD"),
                    rs.getString("NgayLap"),
                    rs.getDouble("TongTien"),
                    rs.getString("MaKH"),
                    rs.getString("NguoiLap")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ChiTietHoaDon> getChiTiet(String maHD) {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT ct.*, sp.TenSP FROM ChiTietHoaDon ct JOIN SanPham sp ON ct.MaSP = sp.MaSP WHERE ct.MaHD = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ChiTietHoaDon(
                        rs.getString("MaHD"),
                        rs.getString("MaSP"),
                        rs.getString("TenSP"),
                        rs.getInt("SoLuong"),
                        rs.getDouble("DonGia"),
                        rs.getDouble("ThanhTien")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Doanh thu theo ngày: yyyy-MM-dd
    public double getDoanhThuTheoNgay(String ngay) {
        String sql = "SELECT COALESCE(SUM(TongTien), 0) FROM HoaDon WHERE NgayLap LIKE ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ngay + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Doanh thu theo tháng: yyyy-MM
    public double getDoanhThuTheoThang(String thang) {
        String sql = "SELECT COALESCE(SUM(TongTien), 0) FROM HoaDon WHERE NgayLap LIKE ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, thang + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Top sản phẩm bán chạy
    public List<Object[]> getTopSanPham(int limit) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ct.MaSP, sp.TenSP, SUM(ct.SoLuong) as TongBan, SUM(ct.ThanhTien) as DoanhThu " +
                     "FROM ChiTietHoaDon ct JOIN SanPham sp ON ct.MaSP = sp.MaSP " +
                     "GROUP BY ct.MaSP, sp.TenSP ORDER BY TongBan DESC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Object[]{rs.getString("MaSP"), rs.getString("TenSP"), rs.getInt("TongBan"), rs.getDouble("DoanhThu")});
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean createHoaDon(HoaDon hd, List<ChiTietHoaDon> details) {
        String sqlHD = "INSERT INTO HoaDon (MaHD, NgayLap, TongTien, MaKH, NguoiLap) VALUES (?, ?, ?, ?, ?)";
        String sqlCT = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ?";

        try {
            connection.setAutoCommit(false); // Bắt đầu Transaction

            // 1. Chèn Hóa đơn
            try (PreparedStatement psHD = connection.prepareStatement(sqlHD)) {
                psHD.setString(1, hd.getMaHD());
                psHD.setString(2, hd.getNgayLap());
                psHD.setDouble(3, hd.getTongTien());
                psHD.setString(4, hd.getMaKH());
                psHD.setString(5, hd.getNguoiLap());
                psHD.executeUpdate();
            }

            // 2. Chèn Chi tiết hóa đơn và Cập nhật tồn kho
            try (PreparedStatement psCT = connection.prepareStatement(sqlCT);
                 PreparedStatement psStock = connection.prepareStatement(sqlUpdateStock)) {
                
                for (ChiTietHoaDon ct : details) {
                    // Chèn CT
                    psCT.setString(1, ct.getMaHD());
                    psCT.setString(2, ct.getMaSP());
                    psCT.setInt(3, ct.getSoLuong());
                    psCT.setDouble(4, ct.getDonGia());
                    psCT.setDouble(5, ct.getThanhTien());
                    psCT.executeUpdate();

                    // Cập nhật kho
                    psStock.setInt(1, ct.getSoLuong());
                    psStock.setString(2, ct.getMaSP());
                    psStock.executeUpdate();
                }
            }

            connection.commit(); // Thành công hết thì commit
            return true;
        } catch (SQLException e) {
            try {
                connection.rollback(); // Lỗi thì rollback lại toàn bộ
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}
