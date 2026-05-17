package auction.service;

import auction.model.Product;
import auction.repository.ProductRepository;
import auction.utils.ImageUtils;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

public class ProductService {

    //Hàm để Gui gọi
    //Thêm sản phẩm (ĐÃ NÂNG CẤP: Nhận thêm đường dẫn ảnh và ID người bán)
    public void createProduct(String proName, String proType, String description, double startPrice, LocalDateTime startTime, LocalDateTime endTime, File selectedImage, String sellerId) {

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

        //Lưu ảnh vào database/images
        String imagePath = ImageUtils.saveImage(selectedImage);

        //Tạo object Product (Truyền thêm imagePath và sellerId vào Constructor)
        Product product = new Product(proName, proType, description, startPrice, startTime, endTime, imagePath, sellerId);

        //Lưu file
        ProductRepository.saveProduct(product);
    }

    //Xóa sản phẩm
    public void deleteProduct(String proId) {
        // Kiểm tra ID hợp lệ
        if (proId == null || proId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID sản phẩm không hợp lệ!");
        }

        //Kiểm tra tồn tại
        Product product = ProductRepository.findById(proId);
        if (product == null) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm!");
        }

        //Đọc danh sách sản phẩm
        List<Product> products = ProductRepository.readAllProducts();

        //Xóa sản phẩm
        products.removeIf(p -> p.getProId().equals(proId));

        //Ghi đè file
        ProductRepository.writeAllProducts(products);
    }

    //Lấy danh sách sản phẩm
    public List<Product> getAllProducts() {
        return ProductRepository.readAllProducts();
    }

    //Cập nhật thông tin sản phẩm
    public void updateProduct(
            String proId,
            String newProName,
            String newProType,
            String newDescription,
            Double newStartPrice,
            LocalDateTime newEndTime) {
        Product product = ProductRepository.findById(proId);

        if (product == null) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm!");
        }

        //Xác định giá cập nhật
        if (newStartPrice != null && newStartPrice <= 0) {
            throw new IllegalArgumentException("Giá khởi điểm không hợp lệ!");
        }

        //Gọi sản phẩm sau cập nhật
        ProductRepository.updateProductFlexible(
                proId, newProName, newProType, newDescription, newStartPrice, newEndTime);
    }

    //Tìm kiếm theo tên
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return ProductRepository.readAllProducts(); //Không nhập gì thì trả hết danh sách sản phẩm
        }
        return ProductRepository.searchByName(keyword);
    }
}