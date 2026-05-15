package auction.event;
import auction.model.Product;

// chứa dữ liệu winner
public class AuctionResultEvent {
    private final Product product;
    private final String winnerId;
    private final double finalPrice;

    public AuctionResultEvent(Product product, String winnerId, double finalPrice) {
        this.product = product;
        this.winnerId = winnerId;
        this.finalPrice = finalPrice;
    }
    public Product getProduct() {
        return product;
    }
    public String getWinnerId() {
        return winnerId;
    }
    public double getFinalPrice() {
        return finalPrice;
    }
}