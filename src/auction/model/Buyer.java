package auction.model;

public class Buyer extends User {

    public Buyer(String userName, String email, String password) {
        super(userName, email, password);
    }

    public void viewProduct(Product product) {
        System.out.println("Xem sản phẩm: " + product.getProName());
    }

    public void placeBid(Product product, double price) {
        System.out.println("Đặt giá: " + price);
    }

}