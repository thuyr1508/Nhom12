package auction.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {
    // 1. KHAI BÁO BIẾN: Thống nhất lại toàn bộ
    private String userId;
    private String username;
    private String fullName;
    private String dob;
    private String cccd;
    private String phone;
    private String email;
    private String password;

    // THÊM MỚI: Biến kiểm soát trạng thái khóa/mở tài khoản
    private boolean isActive = true; // Mặc định tạo ra là được hoạt động (true)

    // ==========================================
    // THÊM MỚI CHO VÍ ĐIỆN TỬ: Biến lưu số dư
    // ==========================================
    private double balance = 0.0;

    // 2. CONSTRUCTOR 1: Dùng khi ĐĂNG KÝ MỚI (Tự sinh ID)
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

    // THÊM MỚI: CONSTRUCTOR 3 - Dùng khi ĐỌC TỪ FILE (Để giữ nguyên ID cũ không bị đổi)
    public User(String userId, String username, String fullName, String dob, String cccd, String phone, String email, String password) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.dob = dob;
        this.cccd = cccd;
        this.phone = phone;
        this.email = email;
        this.password = password;
    }

    // 4. GETTER & SETTER
    public String getUserId() { return userId; }
    public String getUsername() { return username; }

    //Dùng trong hệ thống đấu giá
    public String getFullName() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Chưa cập nhật";
        }
        return fullName;
    }

    //Dùng cho hệ thống đấu giá
    public String getDob() {
        if (dob == null || dob.trim().isEmpty()) {
            return "Chưa cập nhật";
        }
        return dob;
    }
    public String getCccd() { return cccd; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    // THÊM MỚI: Getter và Setter cho trạng thái hoạt động
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }

    // ==========================================
    // THÊM MỚI CHO VÍ ĐIỆN TỬ: Lấy và Cập nhật số dư
    // ==========================================
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    // 5. CÁC HÀM LOGIC
    public void login() {
        System.out.println("User đăng nhập: " + username);
    }

    public void logout() {
        System.out.println("User đăng xuất: " + username);
    }

    // ==========================================================
    // THÊM MỚI: HÀM ĐỌC DỮ LIỆU TỪ FILE VÀ PHÂN QUYỀN
    // ==========================================================
    public static User fromFileString(String line) {
        String[] parts = line.split("\\|");

        // Bắt lỗi an toàn cho cả file format cũ và format mới
        if (parts.length >= 8) {
            // Format chuẩn mới: userId|username|fullName|dob|cccd|phone|email|password|role|isActive|balance
            String id = parts[0];
            String user = parts[1];
            String name = parts[2];
            String d = parts[3];
            String cId = parts[4];
            String p = parts[5];
            String mail = parts[6];
            String pass = parts[7];
            String role = (parts.length > 8) ? parts[8] : "BUYER"; // Mặc định là Buyer

            // Đọc trạng thái khóa từ file (nếu file cũ chưa có thì mặc định là true)
            boolean active = (parts.length > 9) ? Boolean.parseBoolean(parts[9]) : true;

            // ==========================================
            // THÊM MỚI: Đọc số dư từ ổ cứng (Bắt lỗi tương thích ngược file cũ)
            // ==========================================
            double bal = (parts.length > 10) ? Double.parseDouble(parts[10]) : 0.0;

            User u;
            // PHÂN QUYỀN: Nếu đuôi là ADMIN, tạo object Admin
            if ("ADMIN".equalsIgnoreCase(role)) {
                u = new Admin(id, user, name, d, cId, p, mail, pass);
            } else {
                u = new User(id, user, name, d, cId, p, mail, pass);
            }

            // Set trạng thái hoạt động vừa đọc được cho user này
            u.setActive(active);

            // Set số dư ví điện tử
            u.setBalance(bal);

            return u;

        } else {
            // Format cũ của bạn: username|fullName|dob|cccd|phone|email|password
            return new User(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]);
        }
    }

    // 6. TOSTRING: Đã bổ sung lưu cả userId ở đầu, Role (BUYER) và isActive ở cuối
    @Override
    public String toString() {
        // NỐI THÊM BIẾN BALANCE VÀO CUỐI CHUỖI ĐỂ LƯU XUỐNG FILE
        return userId + "|" + username + "|" + fullName + "|" + dob + "|" + cccd + "|" + phone + "|" + email + "|" + password + "|BUYER|" + isActive + "|" + balance;
    }
}