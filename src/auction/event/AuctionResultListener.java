package auction.event;
import auction.service.RealtimeService;

// kết quả winner
public class AuctionResultListener implements AuctionEventListener {
    // gửi realtime lên client/UI
    private final RealtimeService realtimeService;

    public AuctionResultListener(RealtimeService realtimeService) {
        this.realtimeService = realtimeService;
    }
    @Override
    public void onAuctionFinished(AuctionResultEvent event) {
        // gửi realtime kết quả đấu giá lên UI
        realtimeService.broadcastAuctionResult(
                event.getProduct().getProId(), // mã sản phẩm
                event.getWinnerId(), // người chiến thắng
                event.getFinalPrice() // giá cuối cùng
        );
    }
    @Override
    public void onNewBid(BidEvent event) {
        // không xử lý ở listener này
    }
}