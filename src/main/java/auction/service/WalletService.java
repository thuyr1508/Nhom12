package auction.service;

import auction.model.Transaction;
import auction.model.User;
import auction.repository.FirebaseConfig;
import auction.repository.UserRepository;
import com.google.firebase.database.*;

import java.time.LocalDateTime;
import java.util.*;

public class WalletService {
    private final DatabaseReference transRef;
    private final DatabaseReference paidRef;
    private UserRepository userRepo;

    // Bộ đệm trên RAM
    private List<Transaction> allTransactions = new ArrayList<>();
    private Set<String> paidProducts = new HashSet<>();

    public WalletService(UserRepository userRepo) {
        this.userRepo = userRepo;

        // Khởi tạo nhánh mới trên Đám mây
        this.transRef = FirebaseConfig.getRef().child("transactions");
        this.paidRef = FirebaseConfig.getRef().child("paid_products");

        // 1. Lắng nghe Lịch sử giao dịch Realtime
        this.transRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Transaction> newList = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    try {
                        String transId = child.getKey();
                        String userId = child.child("userId").getValue(String.class);
                        String type = child.child("type").getValue(String.class);
                        Double amount = child.child("amount").getValue(Double.class);
                        String timeStr = child.child("time").getValue(String.class);
                        String note = child.child("note").getValue(String.class);

                        newList.add(new Transaction(transId, userId, type, amount, LocalDateTime.parse(timeStr), note));
                    } catch (Exception e) {
                        System.out.println("Lỗi parse Transaction: " + e.getMessage());
                    }
                }
                allTransactions = newList;
            }
            @Override public void onCancelled(DatabaseError error) {}
        });

        // 2. Lắng nghe Trạng thái hóa đơn Realtime
        this.paidRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Set<String> newSet = new HashSet<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    newSet.add(child.getKey()); // Lưu productId làm Key
                }
                paidProducts = newSet;
            }
            @Override public void onCancelled(DatabaseError error) {}
        });
    }

    public void saveTransaction(Transaction t) {
        // Đẩy 1 giao dịch mới lên Firebase
        String key = transRef.push().getKey();
        if (key == null) key = UUID.randomUUID().toString();

        Map<String, Object> map = new HashMap<>();
        map.put("userId", t.getUserId());
        map.put("type", t.getType());
        map.put("amount", t.getAmount());
        map.put("time", t.getTime().toString());
        map.put("note", t.getNote());

        transRef.child(key).setValueAsync(map);
    }

    public List<Transaction> getHistory(String userId) {
        List<Transaction> list = new ArrayList<>();
        for (Transaction t : allTransactions) {
            if (t.getUserId().equals(userId)) {
                list.add(t);
            }
        }
        // Sắp xếp thời gian mới nhất lên đầu
        list.sort((t1, t2) -> t2.getTime().compareTo(t1.getTime()));
        return list;
    }

    public boolean isProductPaid(String productId) {
        // Kiểm tra xem sản phẩm đã có trên đám mây chưa
        return paidProducts.contains(productId);
    }

    public void markProductAsPaid(String productId) {
        // Ghi nhận hóa đơn đã thanh toán lên Firebase
        paidRef.child(productId).setValueAsync(true);
    }

    public boolean deposit(User user, double amount) {
        if (amount <= 0) return false;
        user.setBalance(user.getBalance() + amount);
        userRepo.saveUsers(userRepo.getAllUsers()); // Sync số dư lên mây
        saveTransaction(new Transaction(user.getUserId(), "NẠP TIỀN", amount, "Nạp tiền vào ví hệ thống"));
        return true;
    }

    public boolean withdraw(User user, double amount) {
        if (amount <= 0 || user.getBalance() < amount) return false;
        user.setBalance(user.getBalance() - amount);
        userRepo.saveUsers(userRepo.getAllUsers()); // Sync số dư lên mây
        saveTransaction(new Transaction(user.getUserId(), "RÚT TIỀN", amount, "Rút tiền về thẻ ngân hàng"));
        return true;
    }

    // Giao dịch chéo: Trừ tiền người mua, Cộng tiền người bán
    public boolean processAuctionPayment(User buyer, User seller, double amount, String productId, String productName) {
        if (isProductPaid(productId)) return true;
        if (buyer.getBalance() < amount) return false;

        buyer.setBalance(buyer.getBalance() - amount);
        saveTransaction(new Transaction(buyer.getUserId(), "THANH TOÁN", amount, "Thanh toán sản phẩm: " + productName));

        seller.setBalance(seller.getBalance() + amount);
        saveTransaction(new Transaction(seller.getUserId(), "NHẬN TIỀN", amount, "Bán thành công: " + productName));

        userRepo.saveUsers(userRepo.getAllUsers());
        markProductAsPaid(productId);

        try {
            java.util.List<auction.model.Product> list = auction.repository.ProductRepository.readAllProducts();
            for (auction.model.Product p : list) {
                if (p.getProId().equals(productId)) {
                    p.setStatus(auction.mode.ProductStatus.PAID);
                    break;
                }
            }
            auction.repository.ProductRepository.writeAllProducts(list);
        } catch (Exception e) {}

        return true;
    }
}