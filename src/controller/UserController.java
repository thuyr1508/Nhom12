package auction.controller;

import auction.model.Buyer;
import auction.model.Product;
import auction.model.User;
import auction.repository.UserRepository;

public class UserController {

    private UserRepository userRepository = new UserRepository();

    // ==============================
    // Đăng ký
    // ==============================
    public void signUp(User user) {
        userRepository.themUser(user);
        System.out.println("Đăng ký thành công");
    }

    // ==============================
    // Đăng nhập
    // ==============================
    public User login(String tenDangNhap) {
        User user = userRepository.timTheoTenDangNhap(tenDangNhap);

        if (user != null) {
            System.out.println("Đăng nhập thành công");
            return user;
        }

        System.out.println("Đăng nhập thất bại");
        return null;
    }

    // ==============================
    // Đăng xuất
    // ==============================
    public void logout(User user) {
        System.out.println("Đăng xuất thành công: " + user.getTenDangNhap());
    }

    // ==============================
    // Nạp tiền
    // ==============================
    public void napTien(User user, double soTien) {
        user.setSoDu(user.getSoDu() + soTien);
        System.out.println("Nạp tiền thành công");
    }

    // ==============================
    // Rút tiền
    // ==============================
    public void rutTien(User user, double soTien) {

        if (user.getSoDu() >= soTien) {
            user.setSoDu(user.getSoDu() - soTien);
            System.out.println("Rút tiền thành công");
        } else {
            System.out.println("Không đủ tiền");
        }
    }

    // ==============================
    // Update profile
    // ==============================
    public void updateProfile(User user, String tenMoi, String emailMoi) {

        user.setTenDangNhap(tenMoi);
        user.setEmail(emailMoi);

        System.out.println("Cập nhật thành công");
    }

    // ==============================
    // Buyer đặt giá
    // ==============================
    public void placeBid(Buyer buyer, Product product, double giaDat) {
        buyer.placeBid(product, giaDat);
    }

    // ==============================
    // Buyer xem sản phẩm
    // ==============================
    public void viewProduct(Buyer buyer, Product product) {
        buyer.viewProduct(product);
    }
}