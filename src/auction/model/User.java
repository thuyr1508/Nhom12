package auction.model;

import java.util.UUID;

public class User {
    // 1. KHAI BÁO BIẾN: Thống nhất lại toàn bộ, dùng 'username' (n thường) và gộp chung
    private String userId;
    private String username;
    private String fullName;
    private String dob;
    private String cccd;
    private String phone;
    private String email;
    private String password;

    // 2. CONSTRUCTOR 1: Đầy đủ thông tin (Đã bổ sung đóng ngoặc và gán đủ biến)
    public User(String username, String fullName, String dob, String cccd, String phone, String email, String password) {
        this.userId = UUID.randomUUID().toString(); // Tự động tạo ID cho user mới
        this.username = username;
        this.fullName = fullName;
        this.dob = dob;
        this.cccd = cccd;
        this.phone = phone;
        this.email = email;
        this.password = password;
    }

    // 3. CONSTRUCTOR 2: Dùng cho đăng nhập/đăng ký nhanh của nhóm
    public User(String username, String email, String password) {
        this.userId = UUID.randomUUID().toString();
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // 4. GETTER & SETTER (Đã xóa các hàm trùng lặp)
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getDob() { return dob; }
    public String getCccd() { return cccd; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    // 5. CÁC HÀM LOGIC (Đã sửa userName thành username)
    public void login() {
        System.out.println("User đăng nhập: " + username);
    }

    public void logout() {
        System.out.println("User đăng xuất: " + username);
    }

    // 6. TOSTRING (Đã đóng ngoặc đúng chuẩn)
    @Override
    public String toString() {
        return username + "|" + fullName + "|" + dob + "|" + cccd + "|" + phone + "|" + email + "|" + password;
    }
}