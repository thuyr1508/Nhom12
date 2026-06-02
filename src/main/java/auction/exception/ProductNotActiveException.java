package auction.exception;

// lỗi product chưa đến lượt đấu giá
public class ProductNotActiveException extends AuctionException {
    private String productId;

    public ProductNotActiveException(String productId) {
        super("Product with ID '" + productId + "' is not active for bidding");
        this.productId = productId;
    }
    public String getProductId() {
        return productId;
    }
}