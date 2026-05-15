package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.SanPham;

public class SanPhamDAO {
    private Connection connection;

    public SanPhamDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<SanPham> getAll() {
        List<SanPham> list = new ArrayList<>();
        String sql = "SELECT * FROM SanPham";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SanPham(
                    rs.getString("MaSP"),
                    rs.getString("TenSP"),
                    rs.getString("LoaiHang"),
                    rs.getString("DonViTinh"),
                    rs.getDouble("GiaNhap"),
                    rs.getDouble("GiaBan"),
                    rs.getInt("SoLuongTon"),
                    rs.getString("HanSuDung"),
                    rs.getString("MaNCC")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<SanPham> search(String keyword) {
        List<SanPham> list = new ArrayList<>();
        String sql = "SELECT * FROM SanPham WHERE MaSP LIKE ? OR TenSP LIKE ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SanPham(
                        rs.getString("MaSP"),
                        rs.getString("TenSP"),
                        rs.getString("LoaiHang"),
                        rs.getString("DonViTinh"),
                        rs.getDouble("GiaNhap"),
                        rs.getDouble("GiaBan"),
                        rs.getInt("SoLuongTon"),
                        rs.getString("HanSuDung"),
                        rs.getString("MaNCC")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(SanPham sp) {
        String sql = "INSERT INTO SanPham (MaSP, TenSP, LoaiHang, DonViTinh, GiaNhap, GiaBan, SoLuongTon, HanSuDung, MaNCC) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, sp.getMaSP());
            ps.setString(2, sp.getTenSP());
            ps.setString(3, sp.getLoaiHang());
            ps.setString(4, sp.getDonViTinh());
            ps.setDouble(5, sp.getGiaNhap());
            ps.setDouble(6, sp.getGiaBan());
            ps.setInt(7, sp.getSoLuongTon());
            ps.setString(8, sp.getHanSuDung());
            ps.setString(9, sp.getMaNCC());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(SanPham sp) {
        String sql = "UPDATE SanPham SET TenSP = ?, LoaiHang = ?, DonViTinh = ?, GiaNhap = ?, " +
                     "GiaBan = ?, SoLuongTon = ?, HanSuDung = ?, MaNCC = ? WHERE MaSP = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, sp.getTenSP());
            ps.setString(2, sp.getLoaiHang());
            ps.setString(3, sp.getDonViTinh());
            ps.setDouble(4, sp.getGiaNhap());
            ps.setDouble(5, sp.getGiaBan());
            ps.setInt(6, sp.getSoLuongTon());
            ps.setString(7, sp.getHanSuDung());
            ps.setString(8, sp.getMaNCC());
            ps.setString(9, sp.getMaSP());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(String id) {
        String sql = "DELETE FROM SanPham WHERE MaSP = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateQuantity(String id, int quantity) {
        String sql = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public SanPham getById(String id) {
        String sql = "SELECT * FROM SanPham WHERE MaSP = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new SanPham(
                        rs.getString("MaSP"), rs.getString("TenSP"),
                        rs.getString("LoaiHang"), rs.getString("DonViTinh"),
                        rs.getDouble("GiaNhap"), rs.getDouble("GiaBan"),
                        rs.getInt("SoLuongTon"), rs.getString("HanSuDung"),
                        rs.getString("MaNCC")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
