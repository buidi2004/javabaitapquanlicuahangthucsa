package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/QuanLyVatTu?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            createTables();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            System.err.println("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void createTables() {
        try (Statement stmt = connection.createStatement()) {

            // 1. Tài khoản
            stmt.execute("CREATE TABLE IF NOT EXISTS TaiKhoan (" +
                    "TenDangNhap VARCHAR(50) PRIMARY KEY, " +
                    "MatKhau VARCHAR(100) NOT NULL, " +
                    "VaiTro VARCHAR(20) NOT NULL" +
                    ");");

            stmt.execute("INSERT IGNORE INTO TaiKhoan (TenDangNhap, MatKhau, VaiTro) VALUES ('admin', 'admin', 'Admin');");
            stmt.execute("INSERT IGNORE INTO TaiKhoan (TenDangNhap, MatKhau, VaiTro) VALUES ('nhanvien', '123456', 'NhanVien');");

            // 2. Khách hàng
            stmt.execute("CREATE TABLE IF NOT EXISTS KhachHang (" +
                    "MaKH VARCHAR(20) PRIMARY KEY, " +
                    "TenKH VARCHAR(100) NOT NULL, " +
                    "SoDienThoai VARCHAR(15)" +
                    ");");

            // 3. Nhà cung cấp
            stmt.execute("CREATE TABLE IF NOT EXISTS NhaCungCap (" +
                    "MaNCC VARCHAR(20) PRIMARY KEY, " +
                    "TenNCC VARCHAR(100) NOT NULL, " +
                    "DiaChi VARCHAR(200), " +
                    "SoDienThoai VARCHAR(15)" +
                    ");");

            // 4. Sản phẩm
            stmt.execute("CREATE TABLE IF NOT EXISTS SanPham (" +
                    "MaSP VARCHAR(20) PRIMARY KEY, " +
                    "TenSP VARCHAR(100) NOT NULL, " +
                    "LoaiHang VARCHAR(50) NOT NULL, " +
                    "DonViTinh VARCHAR(20) NOT NULL, " +
                    "GiaNhap DOUBLE NOT NULL, " +
                    "GiaBan DOUBLE NOT NULL, " +
                    "SoLuongTon INT NOT NULL, " +
                    "HanSuDung VARCHAR(20), " +
                    "MaNCC VARCHAR(20), " +
                    "FOREIGN KEY (MaNCC) REFERENCES NhaCungCap(MaNCC)" +
                    ");");

            // 5. Hóa đơn
            stmt.execute("CREATE TABLE IF NOT EXISTS HoaDon (" +
                    "MaHD VARCHAR(20) PRIMARY KEY, " +
                    "NgayLap VARCHAR(20) NOT NULL, " +
                    "TongTien DOUBLE NOT NULL, " +
                    "MaKH VARCHAR(20), " +
                    "NguoiLap VARCHAR(50), " +
                    "FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH), " +
                    "FOREIGN KEY (NguoiLap) REFERENCES TaiKhoan(TenDangNhap)" +
                    ");");

            // 6. Chi tiết hóa đơn
            stmt.execute("CREATE TABLE IF NOT EXISTS ChiTietHoaDon (" +
                    "MaHD VARCHAR(20) NOT NULL, " +
                    "MaSP VARCHAR(20) NOT NULL, " +
                    "SoLuong INT NOT NULL, " +
                    "DonGia DOUBLE NOT NULL, " +
                    "ThanhTien DOUBLE NOT NULL, " +
                    "PRIMARY KEY (MaHD, MaSP), " +
                    "FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD), " +
                    "FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)" +
                    ");");

            System.out.println("Kết nối MySQL và tạo bảng thành công.");

        } catch (SQLException e) {
            System.err.println("Lỗi tạo bảng: " + e.getMessage());
        }
    }
}
