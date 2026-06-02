package auction.exception;

// lỗi không có product đang đấu giá
public class ActiveProductNotFoundException extends AuctionException {
    public ActiveProductNotFoundException() {
        super("No active product available for bidding!");
    }
}