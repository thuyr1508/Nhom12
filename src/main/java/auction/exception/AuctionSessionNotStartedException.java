package auction.exception;

// lỗi phiên đấu giá chưa bắt đầu
public class AuctionSessionNotStartedException extends AuctionException {
    public AuctionSessionNotStartedException() {
        super("Auction session has not started yet!");
    }
}