package auction.event;

// interface để các client lắng nghe event
public interface AuctionEventListener {

    // khi có bid mới
    void onNewBid(BidEvent event);
}