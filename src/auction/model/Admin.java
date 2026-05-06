package auction.model;

import auction.repository.ProductRepository;
import java.util.*;

public class Admin extends User{
    public Admin(String userName, String email, String password) {
        super(userName, email, password);
    }

    //Duyệt sản phẩm
    public void approveProducts(String proId) {
        List<Product> products = ProductRepository.readAllProducts();

        for (Product p : products) {
            if (p.getProId().equals(proId)) {
                p.approve();
                break;
            }
        }

        ProductRepository.writeAllProducts(products);
    }

    //Từ chối sản phẩm
    public void rejectProduct(String proId) {
        List<Product> products = ProductRepository.readAllProducts();

        for (Product p : products) {
            if (p.getProId().equals(proId)) {
                p.reject();
                break;
            }
        }

        ProductRepository.writeAllProducts(products);
    }
}
