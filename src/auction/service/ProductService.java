package auction.service;

import auction.dto.AuctionRoomItem;
import auction.dto.WinnerInfo;
import auction.mode.ProductStatus;
import auction.model.Product;
import auction.model.User;
import auction.repository.FirebaseConfig;
import auction.repository.ProductRepository;
import auction.repository.UserRepository;
import auction.utils.ImageUtils;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class ProductService {

    //Repository user
    private UserRepository userRepository = new UserRepository();

    //Dùng để lấy người thắng đấu giá
    private BidService bidService;

    //Constructor
    public ProductService() {}

    //Nếu Gui muốn truyền BidService va
    public ProductService(BidService bidService) {
        this.bidService = bidService;
    }

    //Hàm để Gui gọi
    // Thêm sản phẩm (Đã sửa lỗi đồng bộ định dạng Ngày tháng)
    public void createProduct(String proName, String proType, String description, double startPrice, LocalDateTime startTime, LocalDateTime endTime, File selectedImage, String sellerId) {

        // Xác thực dữ liệu (Giữ nguyên)
        if (proName == null || proName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if (startPrice <= 0) {
            throw new IllegalArgumentException("Giá khởi điểm không hợp lệ!");
        }
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Thời gian bắt đầu không hợp lệ!");
        }

        // Xử lý lưu ảnh (Giữ nguyên)
        String imagePath = "NONE";
        if (selectedImage != null) {
            try {
                imagePath = ImageUtils.saveImage(selectedImage);
            } catch (Exception e) {
                System.out.println("Lỗi khi lưu ảnh: " + e.getMessage());
            }
        }

        // Tạo ID duy nhất bằng thời gian thực
        String proId = "PROD_" + System.currentTimeMillis();

        // Tạo object Product
        Product product = new Product(proId, proName, proType, description, startPrice, startTime, endTime, sellerId, imagePath);

        // Đặt trạng thái mặc định là CHỜ DUYỆT
        product.setStatus(ProductStatus.PENDING);

        // CHỮA LỖI CHỐT HẠ Ở ĐÂY:
        // Gọi hàm saveProduct của ông để nó tự động bóc tách thành Map String chuẩn gửi lên Firebase
        ProductRepository.saveProduct(product);
    }

    //Xóa sản phẩm (ĐÃ CHUYỂN SANG XÓA TRÊN FIREBASE)
    public void deleteProduct(String proId) {
        // Kiểm tra ID hợp lệ
        if (proId == null || proId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID sản phẩm không hợp lệ!");
        }

        // Xóa thẳng trên đám mây Firebase (File ProductRepository sẽ tự động lắng nghe và cập nhật danh sách RAM)
        FirebaseConfig.getRef().child("products").child(proId).removeValueAsync();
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

        // Tinh chỉnh tìm kiếm tương thích với dữ liệu realtime
        List<Product> result = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase().trim();
        for (Product p : ProductRepository.readAllProducts()) {
            if (p.getProName().toLowerCase().contains(lowerKeyword)) {
                result.add(p);
            }
        }
        return result;
    }

    //Lấy dữ liệu hiển thị trong phòng đấu
    public List<AuctionRoomItem> getAuctionRoomItems() {

        //Đọc toàn bộ sản phẩm
        List<Product> products = ProductRepository.readAllProducts();

        //Danh sách trả về cho GUi
        List<AuctionRoomItem> result = new ArrayList<>();

        //Duyệt sản phẩm
        for (Product product : products) {

            //Cập nhật trạng thái
            product.updateStatus();

            //Chỉ lấy sản phẩm OPEN
            if (product.getStatus() == ProductStatus.OPEN) {
                String sellerName = "Không xác định";

                //Tìm seller
                if (product.getSellerId() != null) {
                    User seller = userRepository.findById(product.getSellerId());

                    if (seller != null) {
                        sellerName = seller.getUsername();
                    }
                }

                //Tạo item
                AuctionRoomItem item = new AuctionRoomItem(product, sellerName);

                result.add(item);
            }
        }
        return result;
    }

    //Lấy thông tin người thắng
    public WinnerInfo getWinnerInfo(String productId) {
        //Nếu chưa inject BidService
        if(bidService == null) {
            return null;
        }

        //Tìm sản phẩm
        Product product = ProductRepository.findById(productId);

        if (product == null) {
            return null;
        }

        //Gọi BidService xử lý
        return bidService.getWinnerInfo(product);
    }
    // ==========================================
    // DUYỆT SẢN PHẨM (Dành cho Admin)
    // ==========================================
    public void approveProduct(String proId) {
        Product product = auction.repository.ProductRepository.findById(proId);
        if (product != null) {
            // Đổi trạng thái từ PENDING (Chờ duyệt) sang OPEN (Mở bán/Đã duyệt)
            // (Nếu Enum của ông là APPROVED thì ông đổi chữ OPEN thành APPROVED nhé)
            product.setStatus(auction.mode.ProductStatus.OPEN);

            // Lệnh tối quan trọng: Đẩy trạng thái mới lên Firebase để tất cả các máy đều thấy
            auction.repository.ProductRepository.saveProduct(product);

            System.out.println("✅ Đã duyệt sản phẩm và đồng bộ mây thành công: " + product.getProName());
        } else {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm để duyệt!");
        }
    }
}