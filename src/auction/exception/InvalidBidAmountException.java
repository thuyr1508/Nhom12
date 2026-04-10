package auction.exception;

// lỗi giá bid <= 0
public class InvalidBidAmountException extends AuctionException {
    public InvalidBidAmountException() {
        super("Bid amount must be greater than 0!");
    }
}
