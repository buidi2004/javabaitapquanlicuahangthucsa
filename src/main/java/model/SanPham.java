package model;

public class SanPham {
    private String maSP;
    private String tenSP;
    private String loaiHang;
    private String donViTinh;
    private double giaNhap;
    private double giaBan;
    private int soLuongTon;
    private String hanSuDung; // Dạng YYYY-MM-DD
    private String maNCC;

    public SanPham() {}

    public SanPham(String maSP, String tenSP, String loaiHang, String donViTinh, 
                   double giaNhap, double giaBan, int soLuongTon, String hanSuDung, String maNCC) {
        this.maSP = maSP;
        this.tenSP = tenSP;
        this.loaiHang = loaiHang;
        this.donViTinh = donViTinh;
        this.giaNhap = giaNhap;
        this.giaBan = giaBan;
        this.soLuongTon = soLuongTon;
        this.hanSuDung = hanSuDung;
        this.maNCC = maNCC;
    }

    // Getters and Setters
    public String getMaSP() { return maSP; }
    public void setMaSP(String maSP) { this.maSP = maSP; }

    public String getTenSP() { return tenSP; }
    public void setTenSP(String tenSP) { this.tenSP = tenSP; }

    public String getLoaiHang() { return loaiHang; }
    public void setLoaiHang(String loaiHang) { this.loaiHang = loaiHang; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public double getGiaNhap() { return giaNhap; }
    public void setGiaNhap(double giaNhap) { this.giaNhap = giaNhap; }

    public double getGiaBan() { return giaBan; }
    public void setGiaBan(double giaBan) { this.giaBan = giaBan; }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }

    public String getHanSuDung() { return hanSuDung; }
    public void setHanSuDung(String hanSuDung) { this.hanSuDung = hanSuDung; }

    public String getMaNCC() { return maNCC; }
    public void setMaNCC(String maNCC) { this.maNCC = maNCC; }

    @Override
    public String toString() {
        return tenSP + " - " + loaiHang;
    }
}
