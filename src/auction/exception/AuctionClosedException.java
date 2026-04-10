package auction.exception;

// phiên đấu giá đã kết thúc
public class AuctionClosedException extends AuctionException {
    public AuctionException() {
        super("Phiên đấu giá đã kết thúc!");
    }
}