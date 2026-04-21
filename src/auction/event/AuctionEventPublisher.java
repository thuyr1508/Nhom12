package auction.event;
 import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// class quản lý listener và gửi event
public class AuctionEventPublisher {
    private final List<AuctionEventListener> listeners = new CopyOnWriteArrayList<>();

    public void register(AuctionEventListener listener) {
        listeners.add(listener);
    }

    public void unregister(AuctionEventListener listener) {
        listeners.remove(listener);
    }

    public void publishBidEvent(BidEvent event) {
        for (AuctionEventListener listener : listeners) {
            listener.onNewBid(event);
        }
    }
}