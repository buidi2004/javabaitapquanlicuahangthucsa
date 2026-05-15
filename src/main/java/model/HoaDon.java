package model;

public class HoaDon {
    private String maHD;
    private String ngayLap; // YYYY-MM-DD HH:MM:SS
    private double tongTien;
    private String maKH;
    private String nguoiLap; // Tên đăng nhập

    public HoaDon() {}

    public HoaDon(String maHD, String ngayLap, double tongTien, String maKH, String nguoiLap) {
        this.maHD = maHD;
        this.ngayLap = ngayLap;
        this.tongTien = tongTien;
        this.maKH = maKH;
        this.nguoiLap = nguoiLap;
    }

    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }

    public String getNgayLap() { return ngayLap; }
    public void setNgayLap(String ngayLap) { this.ngayLap = ngayLap; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }

    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }

    public String getNguoiLap() { return nguoiLap; }
    public void setNguoiLap(String nguoiLap) { this.nguoiLap = nguoiLap; }
}
