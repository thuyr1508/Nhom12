package auction.event;
 import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// class quản lý listener và gửi event
public class AuctionEventPublisher {
    private final List<AuctionEventListener> listeners = new CopyOnWriteArrayList<>();

    // đăng ký listener
    public void register(AuctionEventListener listener) {
        listeners.add(listener);
    }
    // hủy listner
    public void unregister(AuctionEventListener listener) {
        listeners.remove(listener);
    }

    // có bid mới
    public void publishBidEvent(BidEvent event) {
        // gửi event đến toàn bộ listener
        for (AuctionEventListener listener : listeners) {
            listener.onNewBid(event);
        }
    }

    // kết thúc đấu giá
    public void publishAuctionResultEvent(AuctionResultEvent event) {
        // gửi event kết quả đấu giá
        for (AuctionEventListener listener : listeners) {
            listener.onAuctionFinished(event);
        }
    }
}