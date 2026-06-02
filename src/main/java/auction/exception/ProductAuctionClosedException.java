package auction.exception;

// lỗi product đã kết thúc đấu giá
public class ProductAuctionClosedException extends AuctionException{
    public ProductAuctionClosedException() {
        super("This product auction has ended!");
    }
}
