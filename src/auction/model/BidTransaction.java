package auction.model;

// lịch sử bid
import java.time.LocalDateTime;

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
    @Override
    public String toString() {
        java.time.format.DateTimeFormatter formatter =
                java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return "User: " + bidderId +
                " | Price: " + amount +
                " | Time: " + time.format(formatter);
    }
}