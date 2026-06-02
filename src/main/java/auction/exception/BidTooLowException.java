package auction.exception;

// lỗi giá bid thấp hơn giá hiện tại
public class BidTooLowException extends AuctionException {
    private double bidAmount; // giá người dùng nhập
    private double currentPrice; // giá hiện tại

    public BidTooLowException(double bidAmount, double currentPrice) {
        super("Bid must be greater than the current price: " + currentPrice + " !");

        // lưu lại dữ liệu
        this.bidAmount = bidAmount;
        this.currentPrice = currentPrice;
    }

    // getter để lấy dữ liệu khi catch
    public double getBidAmount() {
        return bidAmount;
    }
    public double getCurrentPrice() {
        return currentPrice;
    }
}