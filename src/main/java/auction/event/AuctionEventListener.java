package auction.event;

// interface để các client lắng nghe event (nhận event)
public interface AuctionEventListener {
    // khi có bid mới
    void onNewBid(BidEvent event);

    // kết thúc đấu giá
    void onAuctionFinished(AuctionResultEvent event);
}