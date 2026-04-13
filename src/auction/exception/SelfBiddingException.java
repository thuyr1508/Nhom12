package auction.exception;

// lỗi tự bid sản phẩm của mình
public class SelfBiddingException extends AuctionException {
    public SelfBiddingException() {
        super("You cannot bid on your own product!");
    }
}