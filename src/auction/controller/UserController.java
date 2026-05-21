package auction.controller;

import auction.model.Buyer;
import auction.model.Product;
import auction.model.User;
import auction.repository.UserRepository;

import java.util.List;

public class UserController {

    private UserRepository repo;
    private List<User> users;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================
    public UserController() {
        repo = new UserRepository();
        users = repo.loadUsers();
    }

    // ==========================================
    // ĐĂNG NHẬP
    // ==========================================
    public boolean login(String input, String password) {

        return users.stream().anyMatch(u ->
                (u.getUsername().equals(input)
                        || u.getCccd().equals(input))
                        && u.getPassword().equals(password)
        );
    }

    // ==========================================
    // LOGIN OBJECT
    // ==========================================
    public void login(User user) {
        user.login();
    }

    // ==========================================
    // LOGOUT
    // ==========================================
    public void logout(User user) {
        user.logout();
    }

    // ==========================================
    // ĐĂNG KÝ
    // ==========================================
    public String register(User newUser, String confirmPass) {

        if (newUser.getUsername().isEmpty()
                || newUser.getPassword().isEmpty()) {

            return "Vui lòng điền đầy đủ thông tin!";
        }

        if (!newUser.getPassword().equals(confirmPass)) {
            return "Mật khẩu xác thực không khớp!";
        }

        boolean exists = users.stream().anyMatch(u ->
                u.getUsername().equals(newUser.getUsername())
                        || u.getCccd().equals(newUser.getCccd())
        );

        if (exists) {
            return "Tên đăng nhập hoặc CCCD đã tồn tại!";
        }

        users.add(newUser);

        repo.saveUsers(users);

        return "SUCCESS";
    }

    // ==========================================
    // QUÊN MẬT KHẨU
    // ==========================================
    public boolean resetPassword(String cccd,
                                 String verifyInfo,
                                 String newPassword) {

        for (User u : users) {

            if (u.getCccd().equals(cccd)
                    && (u.getPhone().equals(verifyInfo)
                    || u.getEmail().equals(verifyInfo))) {

                u.setPassword(newPassword);

                repo.saveUsers(users);

                return true;
            }
        }

        return false;
    }

    // ==========================================
    // CẬP NHẬT PROFILE USER
    // ==========================================
    public boolean updateUserProfile(String userId,
                                     String fullName,
                                     String phone,
                                     String email,
                                     String imagePath) {

        for (User u : users) {

            if (u.getUserId().equals(userId)) {

                u.updateProfile(
                        fullName,
                        phone,
                        email,
                        imagePath
                );

                repo.saveUsers(users);

                return true;
            }
        }

        return false;
    }

    // ==========================================
    // TÌM USER THEO ID
    // ==========================================
    public User findUserById(String userId) {

        for (User u : users) {

            if (u.getUserId().equals(userId)) {
                return u;
            }
        }

        return null;
    }

    // ==========================================
    // LẤY DANH SÁCH USER
    // ==========================================
    public List<User> getAllUsers() {
        return users;
    }

    // ==========================================
    // XEM SẢN PHẨM
    // ==========================================
    public void viewProduct(Buyer buyer, Product product) {
        buyer.viewProduct(product);
    }

    // ==========================================
    // ĐẶT GIÁ
    // ==========================================
    public void placeBid(Buyer buyer,
                         Product product,
                         double price) {

        buyer.placeBid(product, price);
    }
}