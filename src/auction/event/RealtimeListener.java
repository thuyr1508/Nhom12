package auction.event;

import auction.service.RealtimeService;

// xử lý event realtime
public class RealtimeListener implements AuctionEventListener {

    private final RealtimeService realtimeService;

    public RealtimeListener(RealtimeService realtimeService) {
        this.realtimeService = realtimeService;
    }

    // khi có bid mới
    @Override
    public void onNewBid(BidEvent event) {

        // Lấy dữ liệu từ event
        String productId = event.getProduct().getProId();
        String bidderId = event.getBidderId();
        double amount = event.getAmount();

        // Gửi realtime đến client
        realtimeService.broadcastBidUpdate(
                productId,
                bidderId,
                amount,
                event.getProduct().getEndTime()
        );
    }

    // kết thúc đấu giá
    @Override
    public void onAuctionFinished(AuctionResultEvent event) {
        // listener này không xử lý kết quả đấu giá
    }
}