package auction.service;

import auction.mode.ProductStatus;
import auction.model.Product;

// THỜI GIAN
// Kiểm tra hết giờ chưa, phục vụ auto chuyển product
public class AuctionSchedulerService {

     // kiểm tra product đã hết hạn chưa
    public boolean isExpired(Product product) {

        // update trạng thái theo thơif gian
        product.updateStatus();

        // nếu CLOSED -> đã kết thúc
        return product.getStatus() == ProductStatus.CLOSED;
    }
}