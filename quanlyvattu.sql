-- =============================================
-- SCRIPT TẠO DATABASE QUẢN LÝ CỬA HÀNG VẬT TƯ
-- =============================================

CREATE DATABASE IF NOT EXISTS QuanLyVatTu
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE QuanLyVatTu;

-- 1. TÀI KHOẢN
CREATE TABLE IF NOT EXISTS TaiKhoan (
    TenDangNhap VARCHAR(50) PRIMARY KEY,
    MatKhau     VARCHAR(100) NOT NULL,
    VaiTro      VARCHAR(20)  NOT NULL  -- 'Admin', 'NhanVien'
);

INSERT IGNORE INTO TaiKhoan VALUES ('admin',    'admin',  'Admin');
INSERT IGNORE INTO TaiKhoan VALUES ('nhanvien', '123456', 'NhanVien');

-- 2. KHÁCH HÀNG
CREATE TABLE IF NOT EXISTS KhachHang (
    MaKH        VARCHAR(20)  PRIMARY KEY,
    TenKH       VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15)
);

-- 3. NHÀ CUNG CẤP
CREATE TABLE IF NOT EXISTS NhaCungCap (
    MaNCC       VARCHAR(20)  PRIMARY KEY,
    TenNCC      VARCHAR(100) NOT NULL,
    DiaChi      VARCHAR(200),
    SoDienThoai VARCHAR(15)
);

-- 4. SẢN PHẨM
CREATE TABLE IF NOT EXISTS SanPham (
    MaSP        VARCHAR(20)  PRIMARY KEY,
    TenSP       VARCHAR(100) NOT NULL,
    LoaiHang    VARCHAR(50)  NOT NULL,
    DonViTinh   VARCHAR(20)  NOT NULL,
    GiaNhap     DOUBLE       NOT NULL DEFAULT 0,
    GiaBan      DOUBLE       NOT NULL DEFAULT 0,
    SoLuongTon  INT          NOT NULL DEFAULT 0,
    HanSuDung   VARCHAR(20),
    MaNCC       VARCHAR(20),
    FOREIGN KEY (MaNCC) REFERENCES NhaCungCap(MaNCC)
);

-- 5. HÓA ĐƠN
CREATE TABLE IF NOT EXISTS HoaDon (
    MaHD      VARCHAR(20) PRIMARY KEY,
    NgayLap   VARCHAR(30) NOT NULL,
    TongTien  DOUBLE      NOT NULL DEFAULT 0,
    MaKH      VARCHAR(20),
    NguoiLap  VARCHAR(50),
    FOREIGN KEY (MaKH)     REFERENCES KhachHang(MaKH),
    FOREIGN KEY (NguoiLap) REFERENCES TaiKhoan(TenDangNhap)
);

-- 6. CHI TIẾT HÓA ĐƠN
CREATE TABLE IF NOT EXISTS ChiTietHoaDon (
    MaHD      VARCHAR(20) NOT NULL,
    MaSP      VARCHAR(20) NOT NULL,
    SoLuong   INT         NOT NULL,
    DonGia    DOUBLE      NOT NULL,
    ThanhTien DOUBLE      NOT NULL,
    PRIMARY KEY (MaHD, MaSP),
    FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD),
    FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
);

-- =============================================
-- DỮ LIỆU MẪU
-- =============================================

INSERT IGNORE INTO NhaCungCap VALUES
('NCC01', 'Công ty TNHH Vật Tư Nông Nghiệp ABC', 'Đồng Tháp', '0901111111'),
('NCC02', 'Đại lý phân bón Minh Phát',           'Cần Thơ',   '0902222222');

INSERT IGNORE INTO KhachHang VALUES
('KH01', 'Nguyễn Văn A', '0908123456'),
('KH02', 'Trần Thị B',   '0909654321');

INSERT IGNORE INTO SanPham VALUES
('SP01', 'Phân bón NPK 16-16-8',  'Phân bón',  'Bao',  450000, 550000, 100, '2026-12-31', 'NCC01'),
('SP02', 'Hạt giống lúa OM5451',  'Hạt giống', 'Túi',   90000, 120000, 200, '2026-06-30', 'NCC01'),
('SP03', 'Thuốc trừ sâu Regent',  'Thuốc BVTV','Chai',  80000, 110000,  50, '2025-12-31', 'NCC02'),
('SP04', 'Phân bón Urea 46%',     'Phân bón',  'Bao',  380000, 480000, 150, '2027-01-01', 'NCC02');
