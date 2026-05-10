package auction.exception;

public class AuctionException extends RuntimeException {
    public AuctionException(String message) {
        super(message); // gọi constructor của Exception
    }

    // lỗi khác (thêm nguyên nhân gây lỗi)
    public AuctionException(String message, Throwable cause) {
        super(message, cause);
    }
}