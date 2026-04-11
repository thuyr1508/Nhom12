package auction.model;

import auction.mode.ProductStatus;

public class Buyer extends User {

    // Xem sản phẩm
    public void viewProduct(Product product) {
        System.out.println("Xem sản phẩm: " + product.getProName());
    }

    // Đặt giá
    public void placeBid(Product product, double giaDat) {

        if (product.status() != ProductStatus.OPEN) {
            System.out.println("Không thể đặt giá");
            return;
        }

        System.out.println("Đặt giá: " + giaDat);
    }

}