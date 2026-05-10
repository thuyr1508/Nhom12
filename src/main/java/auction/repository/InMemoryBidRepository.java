package auction.repository;

import auction.model.BidTransaction;
import auction.repository.BidRepository;
import java.util.*;
import java.util.stream.Collectors;

// bộ nhớ, lưu dữ liệu trong RAM
public class InMemoryBidRepository implements BidRepository {

    // lưu toàn bộ bid trong hệ thống
    private final List<BidTransaction> bids = new ArrayList<>();

    // thêm bid mới vào danh sách lưu trữ
    @Override
    public void save(BidTransaction bid) {
        bids.add(bid);
    }

    // trả về bản sao toàn bộ danh sách bid (tránh sửa dữ liệu gốc)
    @Override
    public List<BidTransaction> findAll() {
        return new ArrayList<>(bids);
    }

    // lọc và trả về danh sách các bid của 1 sản phẩm cụ thể
    // dùng để xem lịch sử đấu giá của 1 sản phẩm
    @Override
    public List<BidTransaction> findByProductId(String productId) {
        return bids.stream()
                .filter(b -> b.getProductId().equals(productId))
                .collect(Collectors.toList());
    }

    // lọc và trả về danh sách các bid của 1 người dùng cụ thể
    // dùng để kiểm tra lịch sử tham gia đấu giá của user
    @Override
    public List<BidTransaction> findByBidderId(String bidderId) {
        return bids.stream()
                .filter(b -> b.getBidderId().equals(bidderId))
                .collect(Collectors.toList());
    }

    // lấy bid mới nhất của 1 sản phẩm dựa trên thời gian
    // dùng để xác định giá hiện tại hoặc người đang dẫn đầu
    @Override
    public BidTransaction findLatestByProductId(String productId) {
        return bids.stream()
                .filter(b -> b.getProductId().equals(productId))
                .max(Comparator.comparing(BidTransaction::getTime))
                .orElse(null); // trả về null nếu chưa có bid nào
    }

    // xóa toàn bộ dữ liệu bid trong bộ nhớ
    @Override
    public void clear() {
        bids.clear();
    }
}