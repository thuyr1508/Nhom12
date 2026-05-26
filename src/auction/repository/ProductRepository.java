package auction.repository;

import auction.model.Product;
import auction.mode.ProductStatus;
import com.google.firebase.database.*;
import javafx.application.Platform;

import java.time.LocalDateTime;
import java.util.*;

public class ProductRepository {
    private static final DatabaseReference prodRef = FirebaseConfig.getRef().child("products");
    private static List<Product> productsList = new ArrayList<>();
    private static Runnable onDataChangedCallback;

    // =========================================================================
    // 1. CƠ CHẾ ĐÁM MÂY: Bật lắng nghe 1 lần duy nhất (Static method)
    // =========================================================================
    public static void startRealtimeProductSync() {
        prodRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Product> newList = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    try {
                        String proId = snapshot.child("proId").getValue(String.class);
                        String proName = snapshot.child("proName").getValue(String.class);
                        String proType = snapshot.child("proType").getValue(String.class);
                        String description = snapshot.child("description").getValue(String.class);
                        String statusStr = snapshot.child("status").getValue(String.class);
                        Double startPrice = snapshot.child("startPrice").getValue(Double.class);
                        Double currentPrice = snapshot.child("currentPrice").getValue(Double.class);
                        String startTimeStr = snapshot.child("startTime").getValue(String.class);
                        String endTimeStr = snapshot.child("endTime").getValue(String.class);
                        String imagePath = snapshot.child("imagePath").getValue(String.class);
                        String sellerId = snapshot.child("sellerId").getValue(String.class);

                        Product p = new Product(
                                proId, proName, proType, description,
                                ProductStatus.valueOf(statusStr),
                                startPrice, currentPrice,
                                LocalDateTime.parse(startTimeStr),
                                LocalDateTime.parse(endTimeStr),
                                "NONE".equals(imagePath) ? null : imagePath,
                                "NONE".equals(sellerId) ? null : sellerId
                        );
                        newList.add(p);
                    } catch (Exception ex) {
                        System.out.println("Lỗi parse sản phẩm từ Cloud: " + ex.getMessage());
                    }
                }
                productsList = newList;
                System.out.println("🔄 Đã đồng bộ danh sách sản phẩm từ Đám mây! Tổng số: " + productsList.size());

                if (onDataChangedCallback != null) {
                    Platform.runLater(onDataChangedCallback);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                System.out.println("Lỗi kết nối bảng Products: " + databaseError.getMessage());
            }
        });
    }

    public static void setOnDataChanged(Runnable callback) {
        onDataChangedCallback = callback;
    }

    // =========================================================================
    // 2. LƯU DUY NHẤT 1 SẢN PHẨM LÊN MÂY (KHÔNG GHI ĐÈ)
    // =========================================================================
    public static void saveProduct(Product product) {
        Map<String, Object> map = new HashMap<>();
        map.put("proId", product.getProId());
        map.put("proName", product.getProName());
        map.put("proType", product.getProType());
        map.put("description", product.getDescription());
        map.put("status", product.getStatus().name());
        map.put("startPrice", product.getStartPrice());
        map.put("currentPrice", product.getCurrentPrice());
        map.put("startTime", product.getStartTime().toString());
        map.put("endTime", product.getEndTime().toString());
        map.put("imagePath", product.getImagePath() != null ? product.getImagePath() : "NONE");
        map.put("sellerId", product.getSellerId() != null ? product.getSellerId() : "NONE");

        prodRef.child(product.getProId()).setValueAsync(map);
    }

    public static List<Product> readAllProducts() {
        return productsList;
    }

    // ĐÃ VÔ HIỆU HÓA HÀM NÀY ĐỂ DIỆT LỖI BÓNG MA SẢN PHẨM
    public static void writeAllProducts(List<Product> products) {
        // Không code gì ở đây cả. Việc đồng bộ đã có Firebase tự lo.
    }

    // =========================================================================
    // 3. CÁC HÀM XỬ LÝ LOGIC CŨ CỦA ÔNG (GIỮ NGUYÊN 100%)
    // =========================================================================
    public static Product findById(String proId) {
        if (proId == null) return null;
        for (Product p : productsList) {
            if (proId.equals(p.getProId())) return p;
        }
        return null;
    }

    public static void updateProductFlexible(
            String proId, String newProName, String newProType,
            String newDescription, Double newStartPrice, LocalDateTime newEndTime) {

        Product p = findById(proId);
        if (p != null) {
            if (newProName != null && !newProName.trim().isEmpty()) p.setProName(newProName);
            if (newProType != null && !newProType.trim().isEmpty()) p.setProType(newProType);
            if (newDescription != null && !newDescription.trim().isEmpty()) p.setDescription(newDescription);
            if (newStartPrice != null && newStartPrice > 0) p.setStartPrice(newStartPrice);
            if (newEndTime != null) p.setEndTime(newEndTime);
            saveProduct(p); // Đẩy cập nhật lên Cloud ngay lập tức
        }
    }

    public static List<Product> searchByName(String keyword) {
        List<Product> result = new ArrayList<>();
        for (Product p : productsList) {
            if (p.getProName().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }
}