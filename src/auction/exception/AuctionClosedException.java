package auction.exception;

// lỗi phiên đấu giá đã kết thúc
public class AuctionClosedException extends AuctionException {
    public AuctionClosedException() {
        super("Auction has already ended!");
    }
}