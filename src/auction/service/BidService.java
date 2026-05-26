package auction.service;

import auction.dto.BidResult;
import auction.dto.WinnerInfo;

import auction.event.*;
import auction.exception.*;
import auction.mode.ProductStatus;

import auction.model.BidTransaction;
import auction.model.Product;
import auction.model.User;

import auction.repository.BidRepository;
import auction.repository.UserRepository;

import java.time.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// XỬ LÝ BID
public class BidService {

    private final BidRepository bidRepository;
    private final RealtimeService realtimeService;
    private final AuctionEventPublisher eventPublisher;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    //Tránh gửi notification nhiều lần
    private final Set<String> notifiedProducts = new HashSet<>();

    // Số giây cuối để kích hoạt gia hạn
    private final int Extend_Threshold = 10;

    // Số giây được gia hạn thêm
    private final int Extend_Time = 60;

    public BidService(BidRepository bidRepository,
                      RealtimeService realtimeService,
                      AuctionEventPublisher eventPublisher,
                      UserRepository userRepository,
                      NotificationService notificationService) {

        this.bidRepository = bidRepository;
        this.realtimeService = realtimeService;
        this.eventPublisher = eventPublisher;
        this.notificationService = notificationService;
        this.userRepository = new UserRepository();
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
                BidTransaction winnerBid =
                        bidRepository.findLatestByProductId(product.getProId());

                // nếu có người thắng
                if (winnerBid != null) {

                    eventPublisher.publishAuctionResultEvent(
                            new AuctionResultEvent(
                                    product,
                                    winnerBid.getBidderId(),
                                    winnerBid.getAmount()
                            )
                    );
                }

                throw new ProductAuctionClosedException();
            }

            // check chưa mở
            if (product.getStatus() != ProductStatus.OPEN) {
                throw new ProductNotActiveException(product.getProId());
            }

            // check thời gian
            if (LocalDateTime.now().isBefore(product.getStartTime())) {
                throw new ProductNotActiveException(product.getProId());
            }

            // check giá hợp lệ
            if (amount <= 0) {
                throw new InvalidBidAmountException();
            }

            // check giá thấp
            if (amount <= product.getCurrentPrice()) {
                throw new BidTooLowException(
                        amount,
                        product.getCurrentPrice()
                );
            }

            // check concurrent
            BidTransaction latestBid =
                    bidRepository.findLatestByProductId(product.getProId());

            // Nếu có người bid trước đó với giá cao hơn → từ chối
            if (latestBid != null) {

                double actualPrice = latestBid.getAmount();
                double expectedPrice = product.getCurrentPrice();

                // nếu giá user gửi <= giá thật -> dữ liệu đã cũ
                if (amount <= actualPrice) {

                    throw new StaleBidException(
                            amount,
                            expectedPrice,
                            actualPrice
                    );
                }
            }

            // tạo bid
            BidTransaction bid = new BidTransaction(
                    product.getProId(),
                    bidderId,
                    amount,
                    LocalDateTime.now()
            );

            // lưu bid
            bidRepository.save(bid);

            // update giá
            product.setCurrentPrice(amount);

            // =========================
            // ANTI-SNIPING
            // =========================

            LocalDateTime now = LocalDateTime.now();

            long secondsLeft = Duration.between(
                    now,
                    product.getEndTime()
            ).getSeconds();

            // Nếu đang trong X giây cuối thì gia hạn
            if (secondsLeft <= Extend_Threshold
                    && secondsLeft > 0) {

                // cộng thêm thời gian
                product.setEndTime(
                        product.getEndTime()
                                .plusSeconds(Extend_Time)
                );
            }

            // =========================
            // EVENT
            // =========================

            // Có bid mới → gửi realtime
            eventPublisher.publishBidEvent(
                    new BidEvent(
                            product,
                            bidderId,
                            amount
                    )
            );

            return new BidResult(
                    true,
                    product.getCurrentPrice(),
                    "Bid successful",
                    product.getEndTime()
            );
        }
    }

    //Lấy bid cao nhất
    public BidTransaction findHighestBid(String productId) {

        List<BidTransaction> bids =
                bidRepository.findByProductId(productId);

        BidTransaction highestBid = null;

        for (BidTransaction bid : bids) {

            if (highestBid == null
                    || bid.getAmount() > highestBid.getAmount()) {

                highestBid = bid;
            }
        }

        return highestBid;
    }

    //Lấy thông tin người thắng
    public WinnerInfo getWinnerInfo(Product product) {

        //Update trạng thái
        product.updateStatus();

        //Auction trạng thái
        if (product.getStatus() != ProductStatus.CLOSED) {
            return null;
        }

        //Lấy bid cao nhất
        BidTransaction highestBid =
                findHighestBid(product.getProId());

        //Không có ai bid
        if (highestBid == null) {
            return null;
        }

        //Tìm user thắng
        User winner =
                userRepository.findById(highestBid.getBidderId());

        if (winner == null) {
            return null;
        }

        return new WinnerInfo(
                winner.getFullName(),
                winner.getDob(),
                highestBid.getAmount()
        );
    }

    //Auction đóng
    public void handleAuctionClose(Product product) {

        //Đã gửi rồi
        if (notifiedProducts.contains(product.getProId())) {
            return;
        }

        WinnerInfo winnerInfo = getWinnerInfo(product);

        //Không có ai bid
        if (winnerInfo == null) {
            return;
        }

        //Tạo message
        String message =
                "Sản phẩm "
                        + product.getProName()
                        + " đã được "
                        + winnerInfo.getWinnerFullName()
                        + " đấu giá thành công với mức giá "
                        + winnerInfo.getWinningAmount()
                        + " đồng!";

        //Gửi seller
        notificationService.sendNotification(
                product.getSellerId(),
                message
        );

        //Đánh dấu đã gửi
        notifiedProducts.add(product.getProId());
    }
}