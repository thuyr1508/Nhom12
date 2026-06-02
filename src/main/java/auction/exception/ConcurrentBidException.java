package auction.exception;

// xung đột khi nhiều người bid
public class ConcurrentBidException extends AuctionException{
    public ConcurrentBidException() {
        super("Concurrent bidding conflict occurred!");
    }
}