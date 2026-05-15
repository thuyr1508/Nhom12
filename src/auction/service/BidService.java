package auction.service;

import auction.event.*;
import auction.exception.*;
import auction.mode.ProductStatus;
import auction.model.BidTransaction;
import auction.model.Product;
import auction.repository.BidRepository;
import auction.dto.BidResult;

import java.time.*;

// XỬ LÝ BID
public class BidService {
    private final BidRepository bidRepository;
    private final RealtimeService realtimeService;
    private final AuctionEventPublisher eventPublisher;

    // Số giây cuối để kích hoạt gia hạn
    private final int Extend_Threshold = 10;

    // Số giây được gia hạn thêm
    private final int Extend_Time = 60;

    public BidService(BidRepository bidRepository,
                      RealtimeService realtimeService,
                      AuctionEventPublisher eventPublisher) {
        this.bidRepository = bidRepository;
        this.realtimeService = realtimeService;
        this.eventPublisher = eventPublisher;
    }

    // ĐẶT BID
    public BidResult placeBid(Product product, String bidderId, double amount) {
        // check sản phẩm
        if (product == null) {
            throw new ProductNotFoundException();
        }
        synchronized (product) {
            // update trạng thái
            product.updateStatus();

            // check đã đóng
            if (product.getStatus() == ProductStatus.CLOSED) {
                // lấy bid mới nhất (người đang thắng cuối cùng)
                BidTransaction winnerBid = bidRepository.findLatestByProductId(product.getProId());

                // nếu có người thắng
                if (winnerBid != null) {
                    eventPublisher.publishAuctionResultEvent(new AuctionResultEvent(product,
                            winnerBid.getBidderId(), // người thắng
                            winnerBid.getAmount() // giá thắng cuối cùng
                    ));
                }
                throw new ProductAuctionClosedException();
            }

            // check chưa mở
            if (product.getStatus() != ProductStatus.OPEN) {
                throw new ProductNotActiveException(product.getProId());
            }
            if (LocalDateTime.now().isBefore(product.getStartTime())) {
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

            //EVENT
            // Có bid mới → gửi thông báo cho toàn hệ thống
            eventPublisher.publishBidEvent(
                    new BidEvent(product, bidderId, amount)
            );

            return new BidResult(
                    true,
                    product.getCurrentPrice(),
                    "Bid successful",
                    product.getEndTime()
            );
        }
    }
}