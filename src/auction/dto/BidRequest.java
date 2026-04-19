package auction.dto;

// class nhận dữ liệu từ request (UI gửi lên)
public class BidRequest {

    private String bidderId; // id người bid
    private double amount;   // số tiền bid

    // Constructor rỗng (bắt buộc cho Spring)
    public BidRequest() {
    }

    // Getter
    public String getBidderId() {
        return bidderId;
    }

    public double getAmount() {
        return amount;
    }
}