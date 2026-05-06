package auction.model;

import auction.model.Product;
import auction.repository.ProductRepository;
import auction.service.ProductService;

import java.time.LocalDateTime;
import java.util.*;

public class Seller extends User{
    private ProductService productService;

    public Seller(String userName, String email, String password) {
        super(userName, email, password);
        this.productService = new ProductService();
    }

    //Thêm sản phẩm
    public void addProduct(String proName, String proType, String description, double startPrice, LocalDateTime startTime, LocalDateTime endTime) {
        productService.createProduct(proName, proType, description, startPrice, startTime, endTime);
    }

    //Xóa sản phẩm
    public void deleteProduct(String proId) {
        productService.deleteProduct(proId);
    }

    //Cập nhật sản phẩm
    public void updateProduct(String proId, String newProName, String newProType, String newDescription, Double newStartPrice, LocalDateTime newEndTime) {
        productService.updateProduct(proId, newProName, newProType, newDescription, newStartPrice, newEndTime);
    }
}
