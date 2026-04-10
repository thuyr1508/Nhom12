package auction.exception;

// giá bid thấp hơn giá hiện tại
public class InvalidBidException extends AuctionException {
    private double bidAmount; // giá người dùng nhập
    private double currentPrice; // giá hiện tại

    public InvalidBidException(double bidAmount, double currentPrice) {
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