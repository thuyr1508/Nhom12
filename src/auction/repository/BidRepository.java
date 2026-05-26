package auction.repository;

import auction.model.BidTransaction;
import java.util.List;

public interface BidRepository {
    // Lưu 1 bid mới vào hệ thống
    void save(BidTransaction bid);

    // Lấy toàn bộ danh sách
    List<BidTransaction> findAll();

    // Lấy danh sách bid theo mã sản phẩm
    List<BidTransaction> findByProductId(String productId);

    // Lấy danh sách bid theo người dùng
    List<BidTransaction> findByBidderId(String bidderId);

    // Lấy bid cao nhất/mới nhất của 1 sản phẩm
    BidTransaction findLatestByProductId(String productId);

    // Xóa dữ liệu (dùng test)
    void clear();
}