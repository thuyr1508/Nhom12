package auction.repository;

import auction.model.BidTransaction;
import com.google.firebase.database.*;
import javafx.application.Platform;

import java.time.LocalDateTime;
import java.util.*;

public class FirebaseBidRepository implements BidRepository {
    private final DatabaseReference bidRef;
    private List<BidTransaction> bidsList = new ArrayList<>();
    private Runnable onDataChangedCallback;

    public FirebaseBidRepository() {
        this.bidRef = FirebaseConfig.getRef().child("bids");

        // Lắng nghe lịch sử trả giá của toàn bộ phòng đấu giá từ xa
        this.bidRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<BidTransaction> newList = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    try {
                        String productId = snapshot.child("productId").getValue(String.class);
                        String bidderId = snapshot.child("bidderId").getValue(String.class);
                        Double amount = snapshot.child("amount").getValue(Double.class);
                        String timeStr = snapshot.child("time").getValue(String.class);

                        BidTransaction bid = new BidTransaction(productId, bidderId, amount, LocalDateTime.parse(timeStr));
                        newList.add(bid);
                    } catch (Exception e) {
                        System.out.println("Lỗi parse lịch sử Bid: " + e.getMessage());
                    }
                }
                bidsList = newList;
                System.out.println("🔄 Lịch sử trả giá phòng đấu đã đồng bộ! Tổng số lệnh: " + bidsList.size());

                if (onDataChangedCallback != null) {
                    Platform.runLater(onDataChangedCallback);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                System.out.println("Lỗi kết nối bảng Bids: " + databaseError.getMessage());
            }
        });
    }

    public void setOnDataChanged(Runnable callback) {
        this.onDataChangedCallback = callback;
    }

    @Override
    public void save(BidTransaction bid) {
        // Tạo khóa định danh riêng biệt tránh đè dữ liệu lịch sử
        String key = bid.getProductId() + "_" + bid.getBidderId() + "_" + System.currentTimeMillis();

        Map<String, Object> map = new HashMap<>();
        map.put("productId", bid.getProductId());
        map.put("bidderId", bid.getBidderId());
        map.put("amount", bid.getAmount());
        map.put("time", bid.getTime().toString());

        bidRef.child(key).setValueAsync(map);
    }

    @Override
    public List<BidTransaction> findByProductId(String productId) {
        List<BidTransaction> result = new ArrayList<>();
        for (BidTransaction b : bidsList) {
            if (b.getProductId().equals(productId)) {
                result.add(b);
            }
        }
        // Đảm bảo sắp xếp lịch sử bid theo thời gian từ cũ đến mới để UI hiển thị đúng thứ tự
        result.sort(Comparator.comparing(BidTransaction::getTime));
        return result;
    }

    @Override
    public BidTransaction findLatestByProductId(String productId) {
        List<BidTransaction> bids = findByProductId(productId);
        return bids.isEmpty() ? null : bids.get(bids.size() - 1);
    }

    @Override
    public void clear() {
        bidRef.setValueAsync(null);
    }

    @Override
    public List<BidTransaction> findAll() {
        return bidsList;
    }

    @Override
    public List<BidTransaction> findByBidderId(String bidderId) {
        List<BidTransaction> result = new ArrayList<>();
        for (BidTransaction b : bidsList) {
            if (b.getBidderId().equals(bidderId)) {
                result.add(b);
            }
        }
        return result;
    }
}