package auction.service;

import auction.model.BidTransaction;
import java.util.ArrayList;
import java.util.List;

public class RealtimeService {

    // Interface cho client lắng nghe
    public interface Listener {
        void onNewBid(BidTransaction bid);
    }

    // Danh sách client
    private final List<Listener> listeners = new ArrayList<>();

    // Đăng ký client
    public void register(Listener listener) {
        listeners.add(listener);
    }

    // Thông báo khi có bid mới
    public void notifyNewBid(BidTransaction bid) {
        for (Listener l : listeners) {
            l.onNewBid(bid);
        }
    }
}