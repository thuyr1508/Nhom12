package auction.event;

import auction.model.Product;

// dữ liệu gửi khi có bid mới
public class BidEvent {
    private final Product product;
    private final String bidderId;
    private final double amount;

    public BidEvent(Product product, String bidderId, double amount) {
        this.product = product;
        this.bidderId = bidderId;
        this.amount = amount;
    }

    public Product getProduct() {
        return product;
    }

    public String getBidderId() {
        return bidderId;
    }

    public double getAmount() {
        return amount;
    }
}