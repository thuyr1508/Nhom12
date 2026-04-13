package auction.exception;

// lỗi user không có quyền bid
public class UserNotAuthorizedToBidException extends AuctionException {
    public UserNotAuthorizedToBidException() {
        super("You are not allowed to place a bid!");
    }
}