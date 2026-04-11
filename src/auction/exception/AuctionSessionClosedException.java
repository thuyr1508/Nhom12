package auction.exception;

// lỗi phiên đấu giá đã kết thúc
public class AuctionSessionClosedException extends AuctionException {
    public AuctionSessionClosedException() {
        super("Auction session has ended!");
    }
}