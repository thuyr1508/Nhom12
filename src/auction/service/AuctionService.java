package auction.service;

import auction.exception.ActiveProductNotFoundException;
import auction.exception.AuctionException;
import auction.exception.AuctionSessionClosedException;
import auction.exception.AuctionSessionNotStartedException;
import auction.model.Product;
import java.util.List;

// ĐIỀU PHỐI
// Quản lí phiên đấu giá, biết đang đấu giá sản phẩm nào, chuyển sản phẩm
public class AuctionService {

    // danh sách sản phẩm sẽ được đấu giá lần lượt
    private final List<Product> products;

    // vị trí sản phẩm hiện tại trong list
    private int currentIndex = -1;

    // sản phẩm đang được đấu giá
    private Product currentProduct;

    // trạng thái phiên
    public boolean isRunning = false;

    public AuctionService(List<Product> products) {
        this.products = products;
    }

    // BẮT ĐẦU PHIÊN
    public void startAuction() throws AuctionSessionNotStartedException {

        // kiểm tra xem có sản phẩm không
        if (products.isEmpty()) {
            throw new AuctionSessionNotStartedException();
        }
        isRunning = true;

        // bắt đầu từ sản phẩm đầu tiên
        currentIndex = 0;
        currentProduct = products.get(currentIndex);

        System.out.println("Start: " + currentProduct.getProName());
    }

    // lấy sản phẩm hiện tại
    public Product getCurrentProduct() throws AuctionException {

        // nếu chưa bắt đầu hoặc đã hết sản phẩm
        if (!isRunning || currentProduct == null) {
            throw new ActiveProductNotFoundException();
        }
        return currentProduct;
    }

    // chuyển sang sản phẩm kế tiếp
    public void nextProduct() throws AuctionException {
        if (!isRunning) {
            throw new AuctionSessionNotStartedException();
        }
        currentIndex++;

        // nếu đã hết sản phẩm
        if (currentIndex >= products.size()) {
            isRunning = false;
            currentProduct = null;
            throw new AuctionSessionClosedException();
        }
        currentProduct = products.get(currentIndex);
        System.out.println("Next: " + currentProduct.getProName());
    }

    // kiểm tra phiên
    public boolean isRunning() {
        return isRunning;
    }
}