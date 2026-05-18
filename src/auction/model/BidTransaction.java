package auction.model;

// lịch sử bid
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BidTransaction {
    private String productId; // id sản phẩm
    private String bidderId; // id của người bid
    private double amount; // số tiền bid
    private LocalDateTime time; // thời gian bid

    public BidTransaction(String productId, String bidderId, double amount, LocalDateTime time) {
        this.productId = productId;
        this.bidderId = bidderId;
        this.amount = amount;
        this.time = time;
    }
    public String getProductId() {
        return productId;
    }
    public String getBidderId() {
        return bidderId;
    }
    public double getAmount() {
        return amount;
    }
    public LocalDateTime getTime() {
        return time;
    }

    //Chuyển thành String để lưu file
    public String toFileString() {
        return productId + "|" +
                bidderId + "|" +
                amount + "|" +
                time;
    }

    //Đọc file
    public static BidTransaction fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new BidTransaction(
                parts[0],
                parts[1],
                Double.parseDouble(parts[2]),
                LocalDateTime.parse(parts[3]));
    }

    //Hiển thị lịch sử Bid
    @Override
    public String toString() {
        java.time.format.DateTimeFormatter formatter =
                java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return "User: " + bidderId +
                " | Price: " + amount +
                " | Time: " + time.format(formatter);
    }
}