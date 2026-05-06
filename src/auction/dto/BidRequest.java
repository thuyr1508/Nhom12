package auction.dto;

// class nhận dữ liệu từ request (UI gửi lên)
public class BidRequest {

    private String productId; // id sản phẩm
    private String bidderId; // id người bid
    private double amount;   // số tiền bid

    // Constructor rỗng (bắt buộc cho Spring)
    public BidRequest() {
    }

    // GETTER
    public String getProductId() {
        return productId;
    }

    public String getBidderId() {
        return bidderId;
    }

    public double getAmount() {
        return amount;
    }

    // SETTER (bắt buộc cho Spring)
    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setBidderId(String bidderId) {
        this.bidderId = bidderId;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}