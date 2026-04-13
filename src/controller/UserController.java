package auction.controller;

import auction.model.Buyer;
import auction.model.Product;
import auction.model.User;

public class UserController {

    // ==============================
    // Login
    // ==============================
    public void login(User user) {
        user.login();
    }

    // ==============================
    // Logout
    // ==============================
    public void logout(User user) {
        user.logout();
    }

    // ==============================
    // Buyer xem sản phẩm
    // ==============================
    public void viewProduct(Buyer buyer, Product product) {
        buyer.viewProduct(product);
    }

    // ==============================
    // Buyer đặt giá
    // ==============================
    public void placeBid(Buyer buyer, Product product, double price) {
        buyer.placeBid(product, price);
    }

}