package auction.service;

import auction.exception.*;
import auction.mode.ProductStatus;
import auction.model.BidTransaction;
import auction.model.Product;
import auction.repository.BidRepository;

import java.time.*;

public class BidService {
    private final BidRepository bidRepository;
    private final RealtimeService realtimeService;

    // Số giây cuối để kích hoạt gia hạn
    private final int Extend_Threshold = 10;

    // Số giây được gia hạn thêm
    private final int Extend_Time = 60;

    public BidService(BidRepository bidRepository, RealtimeService realtimeService) {
        this.bidRepository = bidRepository;
        this.realtimeService = realtimeService;
    }

    // ĐẶT BID
    public synchronized void placeBid(Product product, String bidderId, double amount) throws AuctionException {
        // check sản phẩm
        if (product == null) {
            throw new ActiveProductNotFoundException();
        }

        // update trạng thái
        product.updateStatus();

        // check đã đóng
        if (product.getStatus() == ProductStatus.CLOSED) {
            throw new ProductAuctionClosedException();
        }

        // check chưa mở
        if (product.getStatus() != ProductStatus.OPEN) {
            throw new ProductNotActiveException(product.getProId());
        }

        // check giá hợp lệ
        if (amount <= 0) {
            throw new InvalidBidAmountException();
        }

        // check giá thấp
        if (amount <= product.getCurrentPrice()) {
            throw new BidTooLowException(amount, product.getCurrentPrice());
        }

        // check concurrent
        // lấy bid mới nhất trong hệ thống
        BidTransaction latestBid = bidRepository.findLatestByProductId(product.getProId());

        // Nếu có người bid trước đó với giá cao hơn → từ chối
        if (latestBid != null) {
            double actualPrice = latestBid.getAmount(); // giá thật hiện tại
            double expectedPrice = product.getCurrentPrice(); // giá mà user đang thấy

            // nếu giá mà user gửi <= giá thật -> dữ liệu đã cũ
            if (amount <= actualPrice) {
                throw new StaleBidException(amount, expectedPrice, actualPrice);
            }
        }

        // tạo bid
        BidTransaction bid = new BidTransaction(
                product.getProId(),
                bidderId,
                amount,
                LocalDateTime.now()
        );

        // lưu
        bidRepository.save(bid);

        // update giá
        product.setCurrentPrice(amount);

        // ANTI-SNIPING
        long secondsLeft = Duration.between(
                LocalDateTime.now(),
                product.getEndTime()
        ).getSeconds();

        // Nếu trong X giây cuối → gia hạn
        if (secondsLeft <= Extend_Threshold) {
            product.setEndTime(product.getEndTime().plusSeconds(Extend_Time));
        }

        // ===== 12. REALTIME =====
        realtimeService.notifyNewBid(bid);

        System.out.println("Bid OK: " + bidderId + " - " + amount);
    }
}