package auction.model;

import java.util.UUID;

public class User {

    private String id;
    private String tenDangNhap;
    private String matKhau;
    private int ngaySinh;
    private String email;
    private String sdt;
    private double soDu;
    private String trangThai;

    private String anhDaiDien;
    private String tieuSu;
    private String taiKhoanNganHang;

    public User() {
        this.id = UUID.randomUUID().toString();
        this.trangThai = "ON";
        this.soDu = 0;
    }

    // ======================
    // Getter Setter
    // ======================

    public String getId() {
        return id;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public int getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(int ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public double getSoDu() {
        return soDu;
    }

    public void setSoDu(double soDu) {
        this.soDu = soDu;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getAnhDaiDien() {
        return anhDaiDien;
    }

    public void setAnhDaiDien(String anhDaiDien) {
        this.anhDaiDien = anhDaiDien;
    }

    public String getTieuSu() {
        return tieuSu;
    }

    public void setTieuSu(String tieuSu) {
        this.tieuSu = tieuSu;
    }

    public String getTaiKhoanNganHang() {
        return taiKhoanNganHang;
    }

    public void setTaiKhoanNganHang(String taiKhoanNganHang) {
        this.taiKhoanNganHang = taiKhoanNganHang;
    }

    // ======================
    // Đổi mật khẩu
    // ======================

    public void doiMatKhau(String mkCu, String mkMoi) {

        if (this.matKhau.equals(mkCu)) {
            this.matKhau = mkMoi;
            System.out.println("Đổi mật khẩu thành công");
        } else {
            System.out.println("Mật khẩu cũ không đúng");
        }

    }

    // ======================
    // Nạp tiền
    // ======================

    public void napTien(double soTien) {
        this.soDu += soTien;
    }

    // ======================
    // Rút tiền
    // ======================

    public void rutTien(double soTien) {

        if (soDu >= soTien) {
            soDu -= soTien;
        } else {
            System.out.println("Không đủ tiền");
        }

    }

}