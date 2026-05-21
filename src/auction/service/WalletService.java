package auction.service;

import auction.model.Transaction;
import auction.model.User;
import auction.repository.UserRepository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class WalletService {
    private static final String TRANSACTION_FILE = "database/transactions.txt";
    private static final String PAID_PRODUCTS_FILE = "database/paid_products.txt";
    private UserRepository userRepo;

    public WalletService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public void saveTransaction(Transaction t) {
        try {
            File file = new File(TRANSACTION_FILE);
            file.getParentFile().mkdirs();
            BufferedWriter bw = new BufferedWriter(new FileWriter(file, true));
            bw.write(t.toFileString()); bw.newLine(); bw.close();
        } catch (Exception e) {}
    }

    public List<Transaction> getHistory(String userId) {
        List<Transaction> list = new ArrayList<>();
        try {
            File file = new File(TRANSACTION_FILE);
            if (!file.exists()) return list;
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Transaction t = Transaction.fromFileString(line);
                if (t.getUserId().equals(userId)) list.add(t);
            }
            br.close();
        } catch (Exception e) {}
        list.sort((t1, t2) -> t2.getTime().compareTo(t1.getTime()));
        return list;
    }

    // Kiểm tra xem sản phẩm này đã được trả tiền chưa
    public boolean isProductPaid(String productId) {
        try {
            File file = new File(PAID_PRODUCTS_FILE);
            if (!file.exists()) return false;
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().equals(productId)) {
                    br.close();
                    return true;
                }
            }
            br.close();
        } catch (Exception e) {}
        return false;
    }

    // Ghi nhớ sản phẩm đã thanh toán
    public void markProductAsPaid(String productId) {
        try {
            File file = new File(PAID_PRODUCTS_FILE);
            file.getParentFile().mkdirs();
            BufferedWriter bw = new BufferedWriter(new FileWriter(file, true));
            bw.write(productId); bw.newLine(); bw.close();
        } catch (Exception e) {}
    }

    public boolean deposit(User user, double amount) {
        if (amount <= 0) return false;
        user.setBalance(user.getBalance() + amount);
        userRepo.saveUsers(userRepo.getAllUsers());
        saveTransaction(new Transaction(user.getUserId(), "NẠP TIỀN", amount, "Nạp tiền vào ví hệ thống"));
        return true;
    }

    public boolean withdraw(User user, double amount) {
        if (amount <= 0 || user.getBalance() < amount) return false;
        user.setBalance(user.getBalance() - amount);
        userRepo.saveUsers(userRepo.getAllUsers());
        saveTransaction(new Transaction(user.getUserId(), "RÚT TIỀN", amount, "Rút tiền về thẻ ngân hàng"));
        return true;
    }

    // Thanh toán chéo giữa người mua và người bán
    public boolean processAuctionPayment(User buyer, User seller, double amount, String productId, String productName) {
        if (isProductPaid(productId)) return true;
        if (buyer.getBalance() < amount) return false; // Không đủ tiền

        // Trừ tiền người mua
        buyer.setBalance(buyer.getBalance() - amount);
        saveTransaction(new Transaction(buyer.getUserId(), "THANH TOÁN", amount, "Thanh toán sản phẩm: " + productName));

        // Cộng tiền người bán
        seller.setBalance(seller.getBalance() + amount);
        saveTransaction(new Transaction(seller.getUserId(), "NHẬN TIỀN", amount, "Bán thành công: " + productName));

        userRepo.saveUsers(userRepo.getAllUsers());
        markProductAsPaid(productId);
        return true;
    }
}