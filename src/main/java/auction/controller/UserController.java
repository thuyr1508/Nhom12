package auction.controller;

import auction.model.Buyer;
import auction.model.Product;
import auction.model.User;
import auction.repository.UserRepository;

public class UserController {
    private UserRepository repo;

    // Constructor khởi tạo
    public UserController() {
        repo = new UserRepository();
        // XÓA dòng users = repo.loadUsers() vì Firebase đã tự động xử lý ngầm
    }

    // =======================================================
    // 1 & 2. XỬ LÝ ĐĂNG NHẬP / ĐĂNG KÝ / QUẢN LÝ TÀI KHOẢN
    // (Toàn bộ logic thực đã được chuyển sang AuctionApp.java)
    // Giữ lại vỏ hàm để tránh lỗi đỏ ở các file khác
    // =======================================================

    public boolean login(String input, String password) {
        return false;
    }

    public void login(User user) {
        if(user != null) user.login();
    }

    public void logout(User user) {
        if(user != null) user.logout();
    }

    public String register(User newUser, String confirmPass) {
        return "SUCCESS";
    }

    public boolean resetPassword(String cccd, String verifyInfo, String newPassword) {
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