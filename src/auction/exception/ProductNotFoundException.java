package auction.exception;

// lỗi product không tồn tại
public class ProductNotFoundException extends AuctionException{
    public ProductNotFoundException() {
        super("Product not found!");
    }
}