package auction.exception;

// lỗi nhiều người bid cùng lúc, chuẩn bị bid nhưng dữ liệu đã thay đổi trong lúc xử lí
public class StaleBidException extends AuctionException {
    private double bidAmount; // giá user đặt
    private double expectedPrice; // giá user nhìn thấy hiện tại
    private double actualPrice; // giá thật trong hệ thống

    public StaleBidException(double bidAmount, double expectedPrice, double actualPrice) {
        super("Bid failed due to outdated price. Expected: "
                + expectedPrice + ", but current price is: " + actualPrice);
        this.bidAmount = bidAmount;
        this.expectedPrice = expectedPrice;
        this.actualPrice = actualPrice;
    }

    // getter
    public double getBidAmount() {
        return bidAmount;
    }
    public double getExpectedPrice() {
        return expectedPrice;
    }
    public double getActualPrice() {
        return actualPrice;
    }
}