package auction.dto;

import auction.model.Product;

public class AuctionRoomItem {

    private Product product;
    private String sellerName;

    public AuctionRoomItem(Product product, String sellerName) {
        this.product = product;
        this.sellerName = sellerName;
    }

    public Product getProduct() {
        return product;
    }

    public String getSellerName() {
        return sellerName;
    }
}
