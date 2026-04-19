package auction.event;

import auction.service.RealtimeService;

public class RealtimeListener implements AuctionEventListener {

    private final RealtimeService realtimeService;

    public RealtimeListener(RealtimeService realtimeService) {
        this.realtimeService = realtimeService;
    }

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
}