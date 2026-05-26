package auction.model;

import auction.repository.FirebaseConfig;
import auction.repository.ProductRepository;

public class Admin extends User {

    // ==========================================
    // 1. CÁC CONSTRUCTOR (Khởi tạo đối tượng)
    // ==========================================

    public Admin(String username, String fullName, String dob, String cccd, String phone, String email, String password) {
        super(username, fullName, dob, cccd, phone, email, password);
    }

    public Admin(String username, String email, String password) {
        super(username, email, password);
    }

    public Admin(String userId, String username, String fullName, String dob, String cccd, String phone, String email, String password) {
        super(userId, username, fullName, dob, cccd, phone, email, password);
    }


    // ==========================================
    // 2. CÁC HÀM NGHIỆP VỤ CỦA ADMIN (Đã chuẩn hóa Realtime Firebase)
    // ==========================================

    // Duyệt sản phẩm
    public void approveProducts(String proId) {
        Product p = ProductRepository.findById(proId);
        if (p != null) {
            p.approve(); // Đổi trạng thái trong object
            ProductRepository.saveProduct(p); // Đẩy cập nhật ĐÚNG 1 sản phẩm này lên đám mây
            System.out.println("✅ Đã duyệt và đồng bộ Firebase: " + p.getProName());
        }
    }

    // Từ chối sản phẩm
    public void rejectProduct(String proId) {
        Product p = ProductRepository.findById(proId);
        if (p != null) {
            p.reject(); // Đổi trạng thái trong object
            ProductRepository.saveProduct(p); // Đẩy cập nhật ĐÚNG 1 sản phẩm này lên đám mây
            System.out.println("❌ Đã cấm và đồng bộ Firebase: " + p.getProName());
        }
    }

    // Xóa sản phẩm khỏi hệ thống
    public void deleteProduct(String proId) {
        // Chỉ cần bắn lệnh xóa lên Firebase.
        // Lưới lắng nghe Realtime (ValueEventListener) bên ProductRepository sẽ TỰ ĐỘNG nhận tín hiệu
        // và tự dọn dẹp danh sách cục bộ (RAM) cho tất cả các máy. Ông không cần làm thủ công nữa!
        FirebaseConfig.getRef().child("products").child(proId).removeValueAsync();
        System.out.println("🗑️ Đã xóa vĩnh viễn sản phẩm khỏi Firebase: " + proId);
    }

    // ==========================================
    // 3. ĐỊNH DẠNG LƯU FILE (Giữ nguyên dự phòng)
    // ==========================================
    @Override
    public String toString() {
        return getUserId() + "|" + getUsername() + "|" + getFullName() + "|" + getDob() + "|" + getCccd() + "|" + getPhone() + "|" + getEmail() + "|" + getPassword() + "|ADMIN";
    }
}