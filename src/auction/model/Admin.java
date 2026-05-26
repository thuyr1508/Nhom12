package auction.model;

import auction.repository.FirebaseConfig;
import auction.repository.ProductRepository;
import java.util.List;

public class Admin extends User {

    // ==========================================
    // 1. CÁC CONSTRUCTOR (Khởi tạo đối tượng)
    // ==========================================

    // Constructor 1: Dùng khi tạo Admin mới với đầy đủ thông tin
    public Admin(String username, String fullName, String dob, String cccd, String phone, String email, String password) {
        super(username, fullName, dob, cccd, phone, email, password);
    }

    // Constructor 2: Dùng cho đăng nhập/đăng ký nhanh của nhóm
    public Admin(String username, String email, String password) {
        super(username, email, password);
    }

    // Constructor 3: Dùng khi ĐỌC TỪ FILE lên (Cực kỳ quan trọng để giữ nguyên ID không bị lỗi)
    public Admin(String userId, String username, String fullName, String dob, String cccd, String phone, String email, String password) {
        super(userId, username, fullName, dob, cccd, phone, email, password);
    }


    // ==========================================
    // 2. CÁC HÀM NGHIỆP VỤ CỦA ADMIN (Logic của bạn)
    // ==========================================

    // Duyệt sản phẩm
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

    // Từ chối sản phẩm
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
    //Thêm vào file Admin.java
    //Xóa sản phẩm khỏi hệ thống (Dùng khi Từ chối hoặc khi phiên đã kết thúc)
    // Sửa hàm deleteProduct hoặc hàm xử lý xóa của Admin
    public void deleteProduct(String proId) {
        // 1. Xóa thẳng trên Firebase để nó bay màu vĩnh viễn khỏi đám mây
        FirebaseConfig.getRef().child("products").child(proId).removeValueAsync();

        // 2. Xóa trên danh sách cục bộ hiện tại để tránh hiện lại
        try {
            java.util.List<Product> list = ProductRepository.readAllProducts();
            list.removeIf(p -> p.getProId().equals(proId));
            ProductRepository.writeAllProducts(list); // Cập nhật lại list chuẩn
        } catch (Exception e) {
            System.out.println("Lỗi xóa: " + e.getMessage());
        }
    }

    // ==========================================
    // 3. ĐỊNH DẠNG LƯU FILE
    // ==========================================

    // Ghi đè hàm toString để khi lưu xuống file users.txt, nó có nhận diện "|ADMIN" ở cuối
    @Override
    public String toString() {
        return getUserId() + "|" + getUsername() + "|" + getFullName() + "|" + getDob() + "|" + getCccd() + "|" + getPhone() + "|" + getEmail() + "|" + getPassword() + "|ADMIN";
    }
}