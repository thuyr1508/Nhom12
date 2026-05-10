package auction.controller;

import auction.model.Buyer;
import auction.model.Product;
import auction.model.User;
import auction.repository.UserRepository; // Chỉnh lại import cho đúng chuẩn project
import java.util.List;

public class UserController {
    private UserRepository repo;
    private List<User> users;

    // Constructor khởi tạo và nạp dữ liệu
    public UserController() {
        repo = new UserRepository();
        users = repo.loadUsers(); // Tự động load dữ liệu khi khởi tạo
    }

    // ==============================
    // 1. XỬ LÝ ĐĂNG NHẬP / ĐĂNG XUẤT
    // ==============================

    // Hàm xác thực đăng nhập (trả về true/false)
    public boolean login(String input, String password) {
        return users.stream().anyMatch(u ->
                (u.getUsername().equals(input) || u.getCccd().equals(input)) && u.getPassword().equals(password)
        );
    }

    // Hàm gọi in thông báo đăng nhập (Overloading)
    public void login(User user) {
        user.login();
    }

    public void logout(User user) {
        user.logout();
    }

    // ==============================
    // 2. QUẢN LÝ TÀI KHOẢN
    // ==============================

    public String register(User newUser, String confirmPass) {
        if (newUser.getUsername().isEmpty() || newUser.getPassword().isEmpty()) {
            return "Vui lòng điền đầy đủ thông tin!";
        }
        if (!newUser.getPassword().equals(confirmPass)) {
            return "Mật khẩu xác thực không khớp!";
        }
        boolean exists = users.stream().anyMatch(u ->
                u.getUsername().equals(newUser.getUsername()) || u.getCccd().equals(newUser.getCccd())
        );
        if (exists) {
            return "Tên đăng nhập hoặc CCCD đã tồn tại!";
        }

        // Đã gỡ phần add user này ra khỏi mớ bòng bong bị lồng code
        users.add(newUser);
        repo.saveUsers(users);
        return "SUCCESS";
    }

    public boolean resetPassword(String cccd, String verifyInfo, String newPassword) {
        for (User u : users) {
            // Kiểm tra CCCD và (SĐT hoặc Email)
            if (u.getCccd().equals(cccd) && (u.getPhone().equals(verifyInfo) || u.getEmail().equals(verifyInfo))) {
                u.setPassword(newPassword);
                repo.saveUsers(users);
                return true;
            }
        }
        return false;
    }

    // ==============================
    // 3. TƯƠNG TÁC ĐẤU GIÁ
    // ==============================

    public void viewProduct(Buyer buyer, Product product) {
        buyer.viewProduct(product);
    }

    public void placeBid(Buyer buyer, Product product, double price) {
        buyer.placeBid(product, price);
    }
}