package auction.repository;

import auction.model.BidTransaction;

import java.util.*;

public interface BidRepository {

    // lưu 1 bid mới vào hệ thống
    void save(BidTransaction bid);

    // lấy toàn bộ danh sách các bid đã được thực hiện
    List<BidTransaction> findAll();

    // lấy danh sách bid theo mã sản phẩm
    List<BidTransaction> findByProductId(String productId);

    // lấy danh sách bid theo người dùng (bidder)
    List<BidTransaction> findByBidderId(String bidderId);

    // lấy bid mới nhất của 1 sản phẩm
    BidTransaction findLatestByProductId(String bidderId);

    // xóa toàn bộ dữ liệu bid (dùng khi reset auction / test)
    void clear();
}