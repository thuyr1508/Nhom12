package auction.service;

import auction.model.Product;
import auction.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.List;

public class ProductService {

    //Hàm để Gui gọi
    public void createProduct(String proName, String proType, String description, double startPrice, LocalDateTime startTime, LocalDateTime endTime) {

        //Xác thực dữ liệu
        if (proName == null || proName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }

        if (startPrice <= 0) {
            throw new IllegalArgumentException("Giá khởi điểm không hợp lệ!");
        }

        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Thời gian bắt đầu không hợp lệ!");
        }

        //Tạo object Product
        Product product = new Product(proName, proType, description, startPrice, startTime, endTime);

        //Lưu file
        ProductRepository.saveProduct(product);
    }

    //Lấy danh sách sản phẩm
    public List<Product> getAllProducts() {
        return ProductRepository.readAllProducts();
    }

    //Tìm kiếm theo tên
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return ProductRepository.readAllProducts(); //Không nhập gì thì trả hết danh sách sản phẩm
        }
        return ProductRepository.searchByName(keyword);
    }
}
