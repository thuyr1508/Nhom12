package auction.model;

import java.util.UUID;

public class User {

    // ==========================================
    // 1. THUỘC TÍNH CƠ BẢN
    // ==========================================
    private String userId;
    private String username;
    private String fullName;
    private String dob;
    private String cccd;
    private String phone;
    private String email;
    private String password;

    // ==========================================
    // 2. TRẠNG THÁI TÀI KHOẢN
    // ==========================================
    private boolean isActive = true;

    // ==========================================
    // 3. VÍ ĐIỆN TỬ
    // ==========================================
    private double balance = 0.0;

    // ==========================================
    // 4. ẢNH ĐẠI DIỆN USER
    // ==========================================
    private String imagePath;

    // ==========================================
    // CONSTRUCTOR ĐĂNG KÝ
    // ==========================================
    public User(String username,
                String fullName,
                String dob,
                String cccd,
                String phone,
                String email,
                String password) {

        this.userId = UUID.randomUUID().toString();
        this.username = username;
        this.fullName = fullName;
        this.dob = dob;
        this.cccd = cccd;
        this.phone = phone;
        this.email = email;
        this.password = password;

        // mặc định ảnh user
        this.imagePath = "default-user.png";
    }

    // ==========================================
    // CONSTRUCTOR ĐĂNG NHẬP NHANH
    // ==========================================
    public User(String username,
                String email,
                String password) {

        this.userId = UUID.randomUUID().toString();
        this.username = username;
        this.email = email;
        this.password = password;

        this.imagePath = "default-user.png";
    }

    // ==========================================
    // CONSTRUCTOR ĐỌC FILE
    // ==========================================
    public User(String userId,
                String username,
                String fullName,
                String dob,
                String cccd,
                String phone,
                String email,
                String password,
                String imagePath) {

        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.dob = dob;
        this.cccd = cccd;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.imagePath = imagePath;
    }

    // ==========================================
    // GETTER
    // ==========================================

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Chưa cập nhật";
        }
        return fullName;
    }

    public String getDob() {
        if (dob == null || dob.trim().isEmpty()) {
            return "Chưa cập nhật";
        }
        return dob;
    }

    public String getCccd() {
        return cccd;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public boolean isActive() {
        return isActive;
    }

    public double getBalance() {
        return balance;
    }

    public String getImagePath() {
        return imagePath;
    }

    // ==========================================
    // SETTER
    // ==========================================

    public void setPassword(String password) {
        this.password = password;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    // ==========================================
    // CẬP NHẬT THÔNG TIN USER
    // ==========================================
    public void updateProfile(String fullName,
                              String phone,
                              String email,
                              String imagePath) {

        if (fullName != null && !fullName.trim().isEmpty()) {
            this.fullName = fullName;
        }

        if (phone != null && !phone.trim().isEmpty()) {
            this.phone = phone;
        }

        if (email != null && !email.trim().isEmpty()) {
            this.email = email;
        }

        if (imagePath != null && !imagePath.trim().isEmpty()) {
            this.imagePath = imagePath;
        }
    }

    // ==========================================
    // LOGIN / LOGOUT
    // ==========================================
    public void login() {
        System.out.println("User đăng nhập: " + username);
    }

    public void logout() {
        System.out.println("User đăng xuất: " + username);
    }

    // ==========================================
    // ĐỌC DỮ LIỆU TỪ FILE
    // ==========================================
    public static User fromFileString(String line) {

        String[] parts = line.split("\\|");

        if (parts.length >= 8) {

            String id = parts[0];
            String user = parts[1];
            String name = parts[2];
            String d = parts[3];
            String cId = parts[4];
            String p = parts[5];
            String mail = parts[6];
            String pass = parts[7];

            String role = (parts.length > 8)
                    ? parts[8]
                    : "BUYER";

            boolean active = (parts.length > 9)
                    ? Boolean.parseBoolean(parts[9])
                    : true;

            double bal = (parts.length > 10)
                    ? Double.parseDouble(parts[10])
                    : 0.0;

            String image = (parts.length > 11)
                    ? parts[11]
                    : "default-user.png";

            User u;

            if ("ADMIN".equalsIgnoreCase(role)) {
                u = new Admin(id, user, name, d, cId, p, mail, pass);
            } else {
                u = new User(id, user, name, d, cId, p, mail, pass, image);
            }

            u.setActive(active);
            u.setBalance(bal);
            u.setImagePath(image);

            return u;
        }

        return null;
    }

    // ==========================================
    // LƯU FILE
    // ==========================================
    @Override
    public String toString() {

        return userId + "|" +
                username + "|" +
                fullName + "|" +
                dob + "|" +
                cccd + "|" +
                phone + "|" +
                email + "|" +
                password + "|BUYER|" +
                isActive + "|" +
                balance + "|" +
                imagePath;
    }
}